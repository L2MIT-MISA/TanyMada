package mg.tanymada.agriculture.engine.scoring;

import java.util.List;
import java.util.Map;

public class ResultatScoring {

    private Double scoreBrut;
    private Double scoreFinal;
    private Map<String, Double> scoresGroupes;
    private List<String> criteresBloquants;
    private double poidsTotalUtilise;

    public ResultatScoring(
            Double scoreBrut,
            Double scoreFinal,
            Map<String, Double> scoresGroupes,
            List<String> criteresBloquants,
            double poidsTotalUtilise) {

        this.scoreBrut = scoreBrut;
        this.scoreFinal = scoreFinal;
        this.scoresGroupes = scoresGroupes;
        this.criteresBloquants = criteresBloquants;
        this.poidsTotalUtilise = poidsTotalUtilise;
    }

    public Double getScoreBrut() {
        return scoreBrut;
    }

    public Double getScoreFinal() {
        return scoreFinal;
    }

    public Map<String, Double> getScoresGroupes() {
        return scoresGroupes;
    }

    public List<String> getCriteresBloquants() {
        return criteresBloquants;
    }

    public double getPoidsTotalUtilise() {
        return poidsTotalUtilise;
    }
}