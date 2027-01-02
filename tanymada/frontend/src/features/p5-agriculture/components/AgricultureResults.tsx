import { useState } from "react";

import type {
    AnalyseResponse,
    CultureResultat
} from "../types/agriculture";

interface Props {
    resultat: AnalyseResponse | null;
    loading: boolean;
}

export default function AgricultureResults({ resultat, loading }: Props) {

    if (loading) {
        return (
            <div className="agriculture-results">
                <p> Analyse en cours…</p>
            </div>
        );
    }

    if (!resultat) {
        return (
            <div className="agriculture-results">
                <p>\-== Cliquez sur la carte pour choisir un terrain.</p>
            </div>
        );
    }

    const { classement, criteresManquants, mode } = resultat;

    return (
        <div className="agriculture-results">

            <h3>
                {mode === "LOCALISATION"
                    ? " Analyse par localisation"
                    : " Analyse avec mesures"}
            </h3>

            {criteresManquants.length > 0 && (
                <div className="warning">
                     Mesures manquantes : {criteresManquants.join(", ")}
                </div>
            )}

            {classement.recommandations.length > 0 ? (
                <>
                    <h4> Recommandations ({classement.recommandations.length})</h4>
                    {classement.recommandations.map((c, i) => (
                        <CultureCard key={i} culture={c} type="reco" />
                    ))}
                </>
            ) : (
                <p>
                     Aucune culture pleinement recommandée avec ces données.
                </p>
            )}

            {classement.aConfirmer.length > 0 && (
                <>
                    <h4> À confirmer ({classement.aConfirmer.length})</h4>
                    {classement.aConfirmer.slice(0, 5).map((c, i) => (
                        <CultureCard key={i} culture={c} type="confirmer" />
                    ))}
                    {classement.aConfirmer.length > 5 && (
                        <p className="small">
                            …et {classement.aConfirmer.length - 5} autres.
                        </p>
                    )}
                </>
            )}
        </div>
    );
}

function CultureCard({
    culture,
    type
}: {
    culture: CultureResultat;
    type: "reco" | "confirmer";
}) {
    const [expanded, setExpanded] = useState(false);

    return (
        <div className={`culture-card ${type}`}>
            {/* En-tête */}
            <div
                className="culture-header"
                onClick={() => setExpanded(!expanded)}
                style={{ cursor: "pointer" }}
            >
                <span className="rank">#{culture.classement}</span>
                <strong className="name">{culture.nomFr}</strong>
                <span className="score">{Math.round(culture.scoreFinal)}%</span>
                <span className="confiance" title="Fiabilité des données">
                    📊 {Math.round(culture.scoreConfiance)}%
                </span>
                <span className="toggle">
                    {expanded ? "▲" : "▼"}
                </span>
            </div>

            {/* Badges résumés */}
            <div className="culture-badges">
                {culture.facteursLimitants.length > 0 && (
                    <span className="badge-limitants">
                         {culture.facteursLimitants.length} facteur(s) limitant(s)
                    </span>
                )}
                {culture.criteresNonEvalues.length > 0 && (
                    <span className="badge-manquants">
                         {culture.criteresNonEvalues.length} mesure(s) manquante(s)
                    </span>
                )}
            </div>

            {/* Détails (dépliables) */}
            {expanded && (
                <div className="culture-details">

                    {/* Description */}
                    {culture.description && (
                        <div className="description">
                            <strong> À propos</strong>
                            <p>{culture.description}</p>
                        </div>
                    )}

                    {/* Scores par groupe */}
                    {culture.scoresGroupes && (
                        <div className="groupes-detail">
                            <strong>📊 Scores par groupe</strong>
                            {Object.entries(culture.scoresGroupes).map(([k, v]) => (
                                <div key={k} className="groupe-bar">
                                    <span className="groupe-label">
                                        {k === "climat" ? " Climat" :
                                         k === "sol" ? " Sol" :
                                         k === "relief" ? " Relief" : k}
                                    </span>
                                    <div className="bar-container">
                                        <div
                                            className="bar-fill"
                                            style={{
                                                width: `${v}%`,
                                                background: v >= 80 ? "#16a34a" :
                                                           v >= 50 ? "#f59e0b" : "#dc2626"
                                            }}
                                        />
                                    </div>
                                    <span className="bar-value">
                                        {Math.round(v)}%
                                    </span>
                                </div>
                            ))}
                        </div>
                    )}

                    {/* Facteurs limitants */}
                    {culture.facteursLimitants.length > 0 && (
                        <div className="limitants-detail">
                            <strong> Facteurs limitants</strong>
                            <ul>
                                {culture.facteursLimitants.map(f => (
                                    <li key={f}>{f}</li>
                                ))}
                            </ul>
                        </div>
                    )}

                    {/* Conseils */}
                    {culture.conseils && culture.conseils.length > 0 && (
                        <div className="conseils">
                            <strong> Conseils</strong>
                            <ul>
                                {culture.conseils.map((c, i) => (
                                    <li key={i}>{c}</li>
                                ))}
                            </ul>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
}