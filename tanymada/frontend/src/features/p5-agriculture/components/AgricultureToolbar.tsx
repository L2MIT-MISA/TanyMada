import { useState } from "react";

interface Props {
    loading: boolean;
    hasPoint: boolean;
    onAnalyse: (params: {
        dateDebut: string;
        dateFin: string;
        ph?: number;
        texture?: 'LEGERE' | 'MOYENNE' | 'LOURDE' | 'ORGANIQUE';
    }) => void;
    onReset: () => void;
    erreur: string;
}

export default function AgricultureToolbar({
    loading, hasPoint, onAnalyse, onReset, erreur
}: Props) {

    const [ph, setPh] = useState("");
    const [texture, setTexture] = useState("");
    const [dateDebut, setDateDebut] = useState("2024-01-01");
    const [dateFin, setDateFin] = useState("2024-12-31");

    const handleClick = () => {
        onAnalyse({
            dateDebut,
            dateFin,
            ph: ph ? parseFloat(ph) : undefined,
            texture: texture ? (texture as any) : undefined
        });
    };

    const aDesMesures = ph !== "" || texture !== "";

    return (
        <div className="agriculture-toolbar">

            <h4>📅 Période</h4>
            <div className="form-row">
                <label>
                    Du
                    <input type="date" value={dateDebut}
                           onChange={(e) => setDateDebut(e.target.value)} />
                </label>
                <label>
                    Au
                    <input type="date" value={dateFin}
                           onChange={(e) => setDateFin(e.target.value)} />
                </label>
            </div>

            <h4>🧪 Mesures (optionnel)</h4>
            <div className="form-row">
                <label>
                    pH du sol
                    <input type="number" step="0.1" min="0" max="14"
                           value={ph}
                           onChange={(e) => setPh(e.target.value)}
                           placeholder="ex: 6.5" />
                </label>
                <label>
                    Texture
                    <select value={texture}
                            onChange={(e) => setTexture(e.target.value)}>
                        <option value="">— Non renseignée —</option>
                        <option value="LEGERE">Légère (sableuse)</option>
                        <option value="MOYENNE">Moyenne (limoneuse)</option>
                        <option value="LOURDE">Lourde (argileuse)</option>
                        <option value="ORGANIQUE">Organique</option>
                    </select>
                </label>
            </div>

            <p className="hint">
                {aDesMesures
                    ? "✅ Les recommandations seront fiables."
                    : "💡 Saisissez pH et texture pour des résultats fiables."}
            </p>

            <div className="actions">
                <button
                    onClick={handleClick}
                    disabled={!hasPoint || loading}
                    className="btn-primary"
                >
                    {loading ? "⏳ Analyse…" : "🌱 Analyser"}
                </button>
                <button
                    onClick={onReset}
                    disabled={loading}
                    className="btn-secondary"
                >
                    🔄 Effacer
                </button>
            </div>

            {erreur && <div className="erreur">❌ {erreur}</div>}
        </div>
    );
}