import { useEffect, useRef, useState } from "react";
import maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import "./AgriculturePage.css";

import {
    analyserLocalisation,
    analyserPersonnelle
} from "../services/agricultureService";
import type {
    AnalyseResponse,
    AnalyseRequest,
    AnalysePersonnelleRequest,
    Point
} from "../types/agriculture";

import { initialiserCarte } from "../map/initialiserCarte";
import { configurerCouches } from "../map/configurerCouches";
import { majSource } from "../map/mettreAJourSource";
import { pointGeoJSON } from "../utils/geoJson";

import AgricultureToolbar from "../components/AgricultureToolbar";
import AgricultureResults from "../components/AgricultureResults";

export default function AgriculturePage() {

    const [pret, setPret] = useState(false);
    const [point, setPoint] = useState<Point | null>(null);
    const [resultat, setResultat] = useState<AnalyseResponse | null>(null);
    const [loading, setLoading] = useState(false);
    const [erreur, setErreur] = useState("");

    const ref = useRef<HTMLDivElement>(null);
    const mapRef = useRef<maplibregl.Map | null>(null);

    useEffect(() => {
        const map = initialiserCarte(ref.current!);
        mapRef.current = map;

        map.on("style.load", () => {
            configurerCouches(map);
            setPret(true);
        });

        map.on("click", (e) => {
            setPoint([e.lngLat.lng, e.lngLat.lat]);
            setResultat(null);
            setErreur("");
        });

        return () => {
            map.remove();
            setPret(false);
        };
    }, []);

    useEffect(() => {
        if (!pret) return;
        majSource(mapRef.current, "terrain", pointGeoJSON(point));
    }, [point, pret]);

    const handleAnalyse = async (params: {
        dateDebut: string;
        dateFin: string;
        ph?: number;
        texture?: 'LEGERE' | 'MOYENNE' | 'LOURDE' | 'ORGANIQUE';
    }) => {
        if (!point) return;

        const [lng, lat] = point;
        const requeteBase: AnalyseRequest = {
            latitude: lat,
            longitude: lng,
            dateDebut: params.dateDebut,
            dateFin: params.dateFin
        };

        setLoading(true);
        setErreur("");

        try {
            let rep: AnalyseResponse;

            const aDesMesures = (params.ph !== undefined)
                             || (params.texture !== undefined);

            if (aDesMesures) {
                const reqP: AnalysePersonnelleRequest = {
                    ...requeteBase,
                    mesures: params.ph !== undefined ? { ph: params.ph } : {},
                    textureSol: params.texture
                };
                rep = await analyserPersonnelle(reqP);
            } else {
                rep = await analyserLocalisation(requeteBase);
            }

            setResultat(rep);
        } catch (e: any) {
            console.error(e);
            setErreur(e.message || "Erreur inconnue");
        } finally {
            setLoading(false);
        }
    };

    const handleReset = () => {
        setPoint(null);
        setResultat(null);
        setErreur("");
    };

    return (
        <main>
            <h2>🌱 Recommandations agricoles</h2>
            <p>
                {!point
                    ? "Cliquez sur la carte pour choisir un terrain."
                    : "Renseignez pH et texture (optionnel), puis cliquez sur « Analyser »."}
            </p>

            <div className="agriculture-grid">
                <section>
                    <div ref={ref} className="agriculture-map" />
                </section>

                <section>
                    <AgricultureToolbar
                        loading={loading}
                        hasPoint={point !== null}
                        onAnalyse={handleAnalyse}
                        onReset={handleReset}
                        erreur={erreur}
                    />

                    <AgricultureResults
                        resultat={resultat}
                        loading={loading}
                    />
                </section>
            </div>
        </main>
    );
}