
import type { ReponseZone } from "../types/mining";

import {
    AVERTISSEMENT,
    NOMS_STATUT
} from "../utils/miningConstants";

interface MiningResultsProps 
{
    resultats: ReponseZone | null;
    figee: boolean;
    erreur: string;
}

export default function MiningResults({
    resultats,
    figee,
    erreur
}: MiningResultsProps) {

    const n = resultats?.indices.length ?? 0;
    return (
        <aside className="panneau" aria-live="polite">
            <h3>
                {resultats
                    ? n === 0
                        ? "Aucun indice dans la zone"
                        : `${n} indice(s) dans la zone`
                    : "Résultats"}
            </h3>

            {erreur && (
                <p className="erreur">{erreur}</p>
            )}

            {!figee && !erreur && (
                <p className="discret">
                    Dessine une zone, puis clique sur « Terminer la zone ».
                </p>
            )}

            {figee && !resultats && !erreur && (
                <p className="discret">
                    Recherche en cours…
                </p>
            )}

            {resultats && (
                <ul className="liste-indices">

                    {resultats.indices.map((i) => (
                        <li key={i.id}>

                            <strong>{i.nom}</strong>

                            <span className={`badge-statut ${i.statut}`}>
                                {NOMS_STATUT[i.statut] ?? i.statut}
                            </span>

                            <div className="detail">
                                {i.substance} — lon {i.longitude.toFixed(3)},
                                lat {i.latitude.toFixed(3)} — {i.source}
                            </div>

                        </li>
                    ))}

                </ul>
            )}

            {/* Avertissement toujours affiché */}
            <p className="avertissement">
                {resultats?.avertissement ?? AVERTISSEMENT}
            </p>

        </aside>
    );
}
