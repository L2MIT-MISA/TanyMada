package mg.tanymada.agriculture.engine.recommendation;

import java.util.List;
import java.util.Map;
import mg.tanymada.agriculture.engine.scoring.CritereNonEvalue;

public class ResultatCulture {

    private String codeCulture;
    private Double scoreBrut;
    private Double scoreFinal;
    private Map<String, Double> scoresCriteres;
    private List<CritereNonEvalue> criteresNonEvalues;
    private Map<String, Double> scoresGroupes;
    private List<String> criteresBloquants;
    private double poidsTotalUtilise;
    private Integer classement;

    public ResultatCulture(
            String codeCulture,
            Double scoreBrut,
            Double scoreFinal,
            Map<String, Double> scoresCriteres,
            List<CritereNonEvalue> criteresNonEvalues,
            Map<String, Double> scoresGroupes,
            List<String> criteresBloquants,
            double poidsTotalUtilise) {

        this.codeCulture = codeCulture;
        this.scoreBrut = scoreBrut;
        this.scoreFinal = scoreFinal;
        this.scoresCriteres = scoresCriteres;
        this.criteresNonEvalues = criteresNonEvalues;
        this.scoresGroupes = scoresGroupes;
        this.criteresBloquants = criteresBloquants;
        this.poidsTotalUtilise = poidsTotalUtilise;
    }

    public String getCodeCulture() {
        return codeCulture;
    }

    public Double getScoreBrut() {
        return scoreBrut;
    }

    public Double getScoreFinal() {
        return scoreFinal;
    }

    public Map<String, Double> getScoresCriteres() {
        return scoresCriteres;
    }

    public List<CritereNonEvalue> getCriteresNonEvalues() {
        return criteresNonEvalues;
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

    public Integer getClassement() {
        return classement;
    }

    public void setClassement(Integer classement) {
        this.classement = classement;
    }
}