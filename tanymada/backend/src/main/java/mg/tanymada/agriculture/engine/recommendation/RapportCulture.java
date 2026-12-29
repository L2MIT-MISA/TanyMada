package mg.tanymada.agriculture.engine.recommendation;

import java.util.List;
import java.util.Map;

import mg.tanymada.agriculture.engine.scoring.CritereNonEvalue;

public class RapportCulture {

    private String codeCulture;
    private Integer classement;

    private Double scoreBrut;
    private Double scoreFinal;
    private String statutEvaluation;

    private Map<String, AnalyseCritere> compatibiliteCriteres;
    private Map<String, Double> scoresGroupes;

    private List<String> facteursLimitants;
    private List<String> criteresBloquants;
    private List<CritereNonEvalue> criteresNonEvalues;

    private String compatibiliteTexture;
    private double poidsTotalUtilise;

    public RapportCulture(
            String codeCulture,
            Integer classement,
            Double scoreBrut,
            Double scoreFinal,
            String statutEvaluation,
            Map<String, AnalyseCritere> compatibiliteCriteres,
            Map<String, Double> scoresGroupes,
            List<String> facteursLimitants,
            List<String> criteresBloquants,
            List<CritereNonEvalue> criteresNonEvalues,
            String compatibiliteTexture,
            double poidsTotalUtilise) {

        this.codeCulture = codeCulture;
        this.classement = classement;
        this.scoreBrut = scoreBrut;
        this.scoreFinal = scoreFinal;
        this.statutEvaluation = statutEvaluation;
        this.compatibiliteCriteres = compatibiliteCriteres;
        this.scoresGroupes = scoresGroupes;
        this.facteursLimitants = facteursLimitants;
        this.criteresBloquants = criteresBloquants;
        this.criteresNonEvalues = criteresNonEvalues;
        this.compatibiliteTexture = compatibiliteTexture;
        this.poidsTotalUtilise = poidsTotalUtilise;
    }

    public String getCodeCulture() {
        return codeCulture;
    }

    public Integer getClassement() {
        return classement;
    }

    public Double getScoreBrut() {
        return scoreBrut;
    }

    public Double getScoreFinal() {
        return scoreFinal;
    }

    public String getStatutEvaluation() {
        return statutEvaluation;
    }

    public Map<String, AnalyseCritere> getCompatibiliteCriteres() {
        return compatibiliteCriteres;
    }

    public Map<String, Double> getScoresGroupes() {
        return scoresGroupes;
    }

    public List<String> getFacteursLimitants() {
        return facteursLimitants;
    }

    public List<String> getCriteresBloquants() {
        return criteresBloquants;
    }

    public List<CritereNonEvalue> getCriteresNonEvalues() {
        return criteresNonEvalues;
    }

    public String getCompatibiliteTexture() {
        return compatibiliteTexture;
    }

    public double getPoidsTotalUtilise() {
        return poidsTotalUtilise;
    }
}