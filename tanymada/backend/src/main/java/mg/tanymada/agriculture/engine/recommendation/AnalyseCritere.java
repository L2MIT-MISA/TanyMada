package mg.tanymada.agriculture.engine.recommendation;

public class AnalyseCritere {

    private Double score;
    private String interpretation;
    private boolean eliminatoire;
    private boolean bloquant;

    public AnalyseCritere(
            Double score,
            String interpretation,
            boolean eliminatoire,
            boolean bloquant) {

        this.score = score;
        this.interpretation = interpretation;
        this.eliminatoire = eliminatoire;
        this.bloquant = bloquant;
    }

    public Double getScore() {
        return score;
    }

    public String getInterpretation() {
        return interpretation;
    }

    public boolean isEliminatoire() {
        return eliminatoire;
    }

    public boolean isBloquant() {
        return bloquant;
    }
}