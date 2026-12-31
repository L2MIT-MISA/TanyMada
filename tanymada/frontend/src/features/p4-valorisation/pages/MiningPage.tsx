import { useEffect, useRef, useState } from "react";
import maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import "./MiningPage.css";

import {tousLesIndices,chercherDansZone}  from "../services/miningService";
import type {Point,IndiceMinier,ReponseZone} from "../types/mining";

import { versGeoJSON,zoneGeoJSON,sommetsGeoJSON } from "../utils/geoJson";

import { initialiserCarte } from "../map/initialiserCarte";

import { configurerCouches } from "../map/configurerCouches";

import { majSource } from "../map/mettreAJourSource";
import MiningMap from "../components/MiningMap";
import MiningToolbar from "../components/MiningToolbar";
import MiningResults from "../components/MiningResults";

export default function MiningPage() 
{
  const [pret, setPret] = useState(false);
  const [indices, setIndices] = useState<IndiceMinier[]>([]);

  /*const points : Point[]=[
      [47.52, -18.02],
      [47.52, -18.02],
      [47.52, -18.02],
  
  ] */
  const [points, setPoints] = useState<Point[]>([]);   // les coins de la zone
  const [figee, setFigee] = useState(false);           // true après « Terminer la zone »


  const [resultats, setResultats] = useState<ReponseZone | null>(null);
  const [erreur, setErreur] = useState("");

  // 1) Créer la carte (une seule fois)
  const ref = useRef<HTMLDivElement>(null);  
  const mapRef = useRef<maplibregl.Map | null>(null);
  const figeeRef = useRef(false); // copie de "figee", lisible par le gestionnaire de clic


  useEffect(() => {
    const map = initialiserCarte(ref.current!);
    mapRef.current = map;

    map.on("style.load",() =>{
      configurerCouches(map);
      setPret(true);
    });

    // Chaque clic ajoute un coin
    map.on("click", (e) => 
    {
      if (figeeRef.current) 
      {
        return;
      }
      else
      {
        setPoints((prev) => 
        [...prev, [e.lngLat.lng, e.lngLat.lat]]
        );
      }
    });

    return () => { 
      map.remove(); 
      setPret(false); 
    };

  }, []);


  // 2) Charger les indices depuis le serveur
  useEffect(() => {

    tousLesIndices()
        .then((resultat) => {
            setIndices(resultat);
        })
        .catch((erreur) => {
            console.error(erreur);
            setErreur(erreur.message);
        });

  }, []);


  // 3) Afficher les indices (en rouge ceux qui sont dans la zone)
  useEffect(() => {
    if (!pret) return;

    const ids = new Set(
        (resultats?.indices ?? []).map((i) => i.id)
    );

    majSource(
        mapRef.current,
        "indices",
        versGeoJSON(indices, ids)
    );

}, [indices, resultats, pret]);


  // 4) Afficher la zone dessinée
  useEffect(() => {
    if (!pret) return;

    majSource(mapRef.current, "zone", zoneGeoJSON(points));

    majSource(mapRef.current, "sommets", sommetsGeoJSON(points));

  }, [points, pret]);


  // --------des bouto
  const terminer = () => 
  {
    figeeRef.current = true;
    setFigee(true);
    setErreur("");

    chercherDansZone(points)
    .then(resultat => 
    {
        setResultats(resultat);
    })
    .catch(erreur =>
    {
        console.error(erreur);
        setErreur(erreur.message);

    });
  };

  const effacer = () => {
    figeeRef.current = false;
    setFigee(false);
    setPoints([]);
    setResultats(null);
    setErreur("");
  };

  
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

        {/*gauche:cartes+boutons*/}
        <section>

          <MiningMap containerRef={ref} />

          <MiningToolbar 
            pointsCount={points.length}
            figee={figee}
            onFinish={terminer}
            onClear={effacer}
          />
          
        </section>

        {/*droite: results */}
          <MiningResults 
          resultats={resultats}
          figee={figee}
          erreur={erreur}
          />
       
      </div>
    </main>
  );
}