package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mg.tanymada.agriculture.engine.scoring.CritereNonEvalue;

public class ResultatCulture {

    public static final String STATUT_RECOMMANDABLE = "RECOMMANDABLE";
    public static final String STATUT_A_CONFIRMER = "A_CONFIRMER";
    public static final String STATUT_BLOQUE = "BLOQUE";
    public static final String STATUT_NON_EVALUE = "NON_EVALUE";

    private String codeCulture;

    private Double scoreBrut;
    private Double scoreFinal;

    private Map<String, Double> scoresCriteres;
    private List<CritereNonEvalue> criteresNonEvalues;

    private Map<String, Double> scoresGroupes;
    private List<String> criteresBloquants;

    private double poidsTotalUtilise;
    private Integer classement;

    private double tauxCouverture;
    private Map<String, Double> tauxCouvertureGroupes;

    private List<String> criteresEliminatoiresInconnus;

    private String statutRecommandation;

    public ResultatCulture(
            String codeCulture,
            Double scoreBrut,
            Double scoreFinal,
            Map<String, Double> scoresCriteres,
            List<CritereNonEvalue> criteresNonEvalues,
            Map<String, Double> scoresGroupes,
            List<String> criteresBloquants,
            double poidsTotalUtilise) {

        this(
                codeCulture,
                scoreBrut,
                scoreFinal,
                scoresCriteres,
                criteresNonEvalues,
                scoresGroupes,
                criteresBloquants,
                poidsTotalUtilise,
                1.0,
                new LinkedHashMap<>(),
                new ArrayList<>(),
                determinerStatutInitial(scoreFinal, criteresBloquants)
        );
    }

    public ResultatCulture(
            String codeCulture,
            Double scoreBrut,
            Double scoreFinal,
            Map<String, Double> scoresCriteres,
            List<CritereNonEvalue> criteresNonEvalues,
            Map<String, Double> scoresGroupes,
            List<String> criteresBloquants,
            double poidsTotalUtilise,
            double tauxCouverture,
            Map<String, Double> tauxCouvertureGroupes,
            List<String> criteresEliminatoiresInconnus,
            String statutRecommandation) {

        this.codeCulture = codeCulture;
        this.scoreBrut = scoreBrut;
        this.scoreFinal = scoreFinal;

        this.scoresCriteres = scoresCriteres == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(scoresCriteres);

        this.criteresNonEvalues = criteresNonEvalues == null
                ? new ArrayList<>()
                : new ArrayList<>(criteresNonEvalues);

        this.scoresGroupes = scoresGroupes == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(scoresGroupes);

        this.criteresBloquants = criteresBloquants == null
                ? new ArrayList<>()
                : new ArrayList<>(criteresBloquants);

        this.poidsTotalUtilise = poidsTotalUtilise;
        this.tauxCouverture = tauxCouverture;

        this.tauxCouvertureGroupes = tauxCouvertureGroupes == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(tauxCouvertureGroupes);

        this.criteresEliminatoiresInconnus =
                criteresEliminatoiresInconnus == null
                        ? new ArrayList<>()
                        : new ArrayList<>(criteresEliminatoiresInconnus);

        this.statutRecommandation = statutRecommandation;
    }


    private static String determinerStatutInitial(
            Double scoreFinal,
            List<String> criteresBloquants) {

        if (scoreFinal == null) {
            return STATUT_NON_EVALUE;
        }

        if (criteresBloquants != null && !criteresBloquants.isEmpty()) {
            return STATUT_BLOQUE;
        }

        return STATUT_RECOMMANDABLE;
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

    public double getTauxCouverture() {
        return tauxCouverture;
    }

    public Map<String, Double> getTauxCouvertureGroupes() {
        return tauxCouvertureGroupes;
    }

    public List<String> getCriteresEliminatoiresInconnus() {
        return criteresEliminatoiresInconnus;
    }

    public String getStatutRecommandation() {
        return statutRecommandation;
    }

    public boolean isRecommandable() {
        return STATUT_RECOMMANDABLE.equals(statutRecommandation);
    }
}