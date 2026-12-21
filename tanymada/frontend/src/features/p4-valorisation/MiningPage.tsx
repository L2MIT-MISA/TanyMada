import { useEffect, useRef, useState } from "react";
import maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import "./MiningPage.css";
import { tousLesIndices, chercherDansZone, IndiceMinier, ReponseZone } from "./api";

type Point = number[]; // [longitude, latitude]

const AVERTISSEMENT =
  "Indices géologiques à titre informatif. Les ressources minières appartiennent " +
  "à la Nation ; seule l'autorité compétente (BCMM) délivre les permis.";

const NOMS_STATUT: Record<string, string> = {
  indice: "indice",
  permis_recherche: "permis de recherche",
  permis_exploitation: "permis d'exploitation",
};

// ---------- Fonctions qui fabriquent le GeoJSON ----------

// Un point par indice. "dansZone" sert à colorer en rouge ceux qui sont dans la zone.
function versGeoJSON(indices: IndiceMinier[], dansZone: Set<string>): GeoJSON.FeatureCollection {
  return {
    type: "FeatureCollection",
    features: indices.map((i) => ({
      type: "Feature",
      properties: { id: i.id, nom: i.nom, statut: i.statut, dansZone: dansZone.has(i.id) },
      geometry: { type: "Point", coordinates: [i.longitude, i.latitude] },
    })),
  };
}

// La zone dessinée : ligne (dès 2 points) + polygone rempli (dès 3 points).
// Un polygone doit être FERMÉ : on répète le premier point à la fin.
function zoneGeoJSON(points: Point[]): GeoJSON.FeatureCollection {
  const features: GeoJSON.Feature[] = [];
  if (points.length >= 2) {
    const contour = points.length >= 3 ? [...points, points[0]] : points;
    features.push({ type: "Feature", properties: {}, geometry: { type: "LineString", coordinates: contour } });
  }
  if (points.length >= 3) {
    features.push({ type: "Feature", properties: {}, geometry: { type: "Polygon", coordinates: [[...points, points[0]]] } });
  }
  return { type: "FeatureCollection", features };
}

function sommetsGeoJSON(points: Point[]): GeoJSON.FeatureCollection {
  return {
    type: "FeatureCollection",
    features: points.map((p) => ({
      type: "Feature",
      properties: {},
      geometry: { type: "Point", coordinates: p },
    })),
  };
}

function majSource(map: maplibregl.Map | null, nom: string, data: GeoJSON.FeatureCollection) {
  const source = map?.getSource(nom) as maplibregl.GeoJSONSource | undefined;
  if (source) source.setData(data);
}

// ---------- La page ----------

export default function MiningPage() {
  const ref = useRef<HTMLDivElement>(null);
  const mapRef = useRef<maplibregl.Map | null>(null);
  const figeeRef = useRef(false); // copie de "figee", lisible par le gestionnaire de clic

  const [pret, setPret] = useState(false);
  const [indices, setIndices] = useState<IndiceMinier[]>([]);
  const [points, setPoints] = useState<Point[]>([]);   // les coins de la zone
  const [figee, setFigee] = useState(false);           // true après « Terminer la zone »
  const [resultats, setResultats] = useState<ReponseZone | null>(null);
  const [erreur, setErreur] = useState("");

  // 1) Créer la carte (une seule fois)
  useEffect(() => {
    const map = new maplibregl.Map({
      container: ref.current!,
      center: [47.5, -19.0],
      zoom: 5,
      doubleClickZoom: false,
      style: {
        version: 8,
        sources: { osm: { type: "raster", tileSize: 256, tiles: ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"], attribution: "© OpenStreetMap" } },
        layers: [
          { id: "fond", type: "background", paint: { "background-color": "#e8eef2" } },
          { id: "osm", type: "raster", source: "osm" },
        ],
      },
    });
    mapRef.current = map;
    map.getCanvas().style.cursor = "crosshair";

    map.on("style.load", () => {
      const vide = { type: "FeatureCollection", features: [] } as GeoJSON.FeatureCollection;
      map.addSource("zone", { type: "geojson", data: vide });
      map.addSource("sommets", { type: "geojson", data: vide });
      map.addSource("indices", { type: "geojson", data: vide });

      map.addLayer({ id: "zone-fill", type: "fill", source: "zone",
        filter: ["==", ["geometry-type"], "Polygon"],
        paint: { "fill-color": "#2563eb", "fill-opacity": 0.15 } });
      map.addLayer({ id: "zone-line", type: "line", source: "zone",
        filter: ["==", ["geometry-type"], "LineString"],
        paint: { "line-color": "#2563eb", "line-width": 2.5 } });
      map.addLayer({ id: "sommets", type: "circle", source: "sommets",
        paint: { "circle-radius": 5, "circle-color": "#ffffff",
                 "circle-stroke-color": "#2563eb", "circle-stroke-width": 2 } });
      map.addLayer({ id: "indices", type: "circle", source: "indices",
        paint: {
          // dans la zone : rouge et plus gros ; sinon couleur selon le statut
          "circle-radius": ["case", ["get", "dansZone"], 10, 7] as unknown as number,
          "circle-color": ["case", ["get", "dansZone"], "#dc2626",
            ["match", ["get", "statut"],
              "permis_recherche", "#f59e0b",
              "permis_exploitation", "#16a34a",
              "#6b7280"]] as unknown as string,
          "circle-stroke-color": "#ffffff",
          "circle-stroke-width": 1.5,
        } });
      setPret(true);
    });

    // Chaque clic ajoute un coin... sauf si la zone est déjà terminée.
    // On lit figeeRef.current (et pas l'état "figee") : ce gestionnaire est créé
    // une seule fois, il verrait sinon toujours l'ancienne valeur.
    map.on("click", (e) => {
      if (figeeRef.current) return;
      setPoints((prev) => [...prev, [e.lngLat.lng, e.lngLat.lat]]);
    });

    return () => { map.remove(); setPret(false); };
  }, []);

  // 2) Charger les indices depuis le serveur
  useEffect(() => {
    tousLesIndices().then(setIndices).catch((e) => setErreur(e.message));
  }, []);

  // 3) Afficher les indices (en rouge ceux qui sont dans la zone)
  useEffect(() => {
    if (!pret) return;
    const ids = new Set((resultats?.indices ?? []).map((i) => i.id));
    majSource(mapRef.current, "indices", versGeoJSON(indices, ids));
  }, [indices, resultats, pret]);

  // 4) Afficher la zone dessinée
  useEffect(() => {
    if (!pret) return;
    majSource(mapRef.current, "zone", zoneGeoJSON(points));
    majSource(mapRef.current, "sommets", sommetsGeoJSON(points));
  }, [points, pret]);

  // ---------- Actions des boutons ----------

  const terminer = () => {
    figeeRef.current = true;
    setFigee(true);
    setErreur("");
    chercherDansZone(points)
      .then(setResultats)
      .catch((e) => setErreur(e.message));
  };

  const effacer = () => {
    figeeRef.current = false;
    setFigee(false);
    setPoints([]);
    setResultats(null);
    setErreur("");
  };

  // ---------- Affichage ----------

  const n = resultats?.indices.length ?? 0;

  return (
    <main>
      <h2>Exploitation minière</h2>
      <p>
        {figee
          ? "Zone terminée. Clique sur « Effacer » pour en dessiner une autre."
          : points.length < 3
            ? "Clique sur la carte pour poser les coins de ta zone (au moins 3). Molette pour zoomer."
            : "Tu peux ajouter d'autres coins, ou cliquer sur « Terminer la zone »."}
      </p>

      <div className="mines-grille">
        {/* Colonne de gauche : la carte et ses boutons */}
        <section>
          <div ref={ref} className="carte" />
          <div className="mines-barre">
            <button onClick={terminer} disabled={figee || points.length < 3}>Terminer la zone</button>
            <button onClick={effacer} disabled={points.length === 0 && !figee}>Effacer</button>
            <span id="compteur">{points.length} coin(s)</span>
          </div>
        </section>

        {/* Colonne de droite : les résultats */}
        <aside className="panneau" aria-live="polite">
          <h3>
            {resultats
              ? n === 0 ? "Aucun indice dans la zone" : `${n} indice(s) dans la zone`
              : "Résultats"}
          </h3>

          {erreur && <p className="erreur">{erreur}</p>}
          {!figee && !erreur && (
            <p className="discret">Dessine une zone, puis clique sur « Terminer la zone ».</p>
          )}
          {figee && !resultats && !erreur && <p className="discret">Recherche en cours…</p>}

          {resultats && (
            <ul className="liste-indices">
              {resultats.indices.map((i) => (
                <li key={i.id}>
                  <strong>{i.nom}</strong>
                  <span className={`badge-statut ${i.statut}`}>{NOMS_STATUT[i.statut] ?? i.statut}</span>
                  <div className="detail">
                    {i.substance} — lon {i.longitude.toFixed(3)}, lat {i.latitude.toFixed(3)} — {i.source}
                  </div>
                </li>
              ))}
            </ul>
          )}

          {/* Toujours affiché, même sans résultat (exigé par le cahier de projet) */}
          <p className="avertissement">{resultats?.avertissement ?? AVERTISSEMENT}</p>
        </aside>
      </div>
    </main>
  );
}