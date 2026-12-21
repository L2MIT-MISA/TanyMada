// Carte interactive (MapLibre). Départ : parcelles colorées selon le statut.
import { useEffect, useRef } from "react";
import maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";

const COULEURS: Record<string, string> = {
  titre: "#16a34a", certifie: "#65a30d", en_cours: "#f59e0b",
  non_formalise: "#9ca3af", litige: "#dc2626", domaine_etat: "#2563eb",
};

export default function MapPage() {
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const map = new maplibregl.Map({
      container: ref.current!,
      center: [47.5, -19.0],
      zoom: 6,
      style: {
        version: 8,
        sources: { osm: { type: "raster", tileSize: 256, tiles: ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"], attribution: "© OpenStreetMap" } },
        layers: [{ id: "osm", type: "raster", source: "osm" }],
      },
    });
    map.on("load", async () => {
      const geojson = await fetch("/api/v1/layers/parcels").then((r) => r.json());
      map.addSource("parcels", { type: "geojson", data: geojson });
      map.addLayer({
        id: "parcels-fill", type: "fill", source: "parcels",
        paint: { "fill-color": ["match", ["get", "statut"], ...Object.entries(COULEURS).flat(), "#000"] as unknown as string, "fill-opacity": 0.6 },
      });
    });
    return () => map.remove();
  }, []);

  return (
    <main>
      <h2>Carte des terrains</h2>
      <div ref={ref} className="carte" />
    </main>
  );
}
