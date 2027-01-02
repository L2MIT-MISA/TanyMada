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
                <p>⏳ Analyse en cours…</p>
            </div>
        );
    }

    if (!resultat) {
        return (
            <div className="agriculture-results">
                <p>👈 Cliquez sur la carte pour choisir un terrain.</p>
            </div>
        );
    }

    const { classement, criteresManquants, mode } = resultat;

    return (
        <div className="agriculture-results">

            <h3>
                {mode === "LOCALISATION"
                    ? "🔍 Analyse par localisation"
                    : "✏️ Analyse avec mesures"}
            </h3>

            {criteresManquants.length > 0 && (
                <div className="warning">
                    ⚠️ Mesures manquantes : {criteresManquants.join(", ")}
                </div>
            )}

            {classement.recommandations.length > 0 ? (
                <>
                    <h4>✅ Recommandations ({classement.recommandations.length})</h4>
                    {classement.recommandations.map((c, i) => (
                        <CultureCard key={i} culture={c} type="reco" />
                    ))}
                </>
            ) : (
                <p>
                    ⚠️ Aucune culture pleinement recommandée avec ces données.
                </p>
            )}

            {classement.aConfirmer.length > 0 && (
                <>
                    <h4>⚠️ À confirmer ({classement.aConfirmer.length})</h4>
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
    return (
        <div className={`culture-card ${type}`}>
            <div className="culture-header">
                <span className="rank">#{culture.classement}</span>
                <strong className="name">{culture.nomFr}</strong>
                <span className="score">{Math.round(culture.scoreFinal)}%</span>
                <span
                    className="confiance"
                    title="Fiabilité des données"
                >
                    📊 {Math.round(culture.scoreConfiance)}%
                </span>
            </div>

            {culture.facteursLimitants.length > 0 && (
                <div className="limitants">
                    ⚠️ Facteurs limitants :{" "}
                    {culture.facteursLimitants.join(", ")}
                </div>
            )}

            {culture.criteresNonEvalues.length > 0 && (
                <div className="manquants">
                    ❓ Manquant : {culture.criteresNonEvalues.join(", ")}
                </div>
            )}
        </div>
    );
}