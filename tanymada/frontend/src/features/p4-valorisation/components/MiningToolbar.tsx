interface MiningToolbarProps{
    pointsCount: number;
    figee: boolean;
    onFinish: () => void;
    onClear: () => void;
}


export default function MiningToolbar({ pointsCount,figee,onFinish,onClear}: MiningToolbarProps)
{
    return (
        <div className="mines-barre">

            <button
                onClick={onFinish}
                disabled={figee || pointsCount < 3}
            >
                Terminer la zone
            </button>

            <button
                onClick={onClear}
                disabled={pointsCount === 0 && !figee}
            >
                Effacer
            </button>

            <span id="compteur">
                {pointsCount} coin(s)
            </span>

        </div>
    );
}


