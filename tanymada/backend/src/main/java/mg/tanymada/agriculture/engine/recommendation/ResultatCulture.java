package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import mg.tanymada.agriculture.engine.scoring.CritereNonEvalue;

public class ResultatCulture {

    public static final String STATUT_RECOMMANDABLE = "RECOMMANDABLE";
    public static final String STATUT_A_CONFIRMER = "A_CONFIRMER";
    public static final String STATUT_BLOQUE = "BLOQUE";
    public static final String STATUT_NON_EVALUE = "NON_EVALUE";

    private String codeCulture;
    /** Nom français pour l'affichage frontend (ex: "Riz irrigué"). */
    private String nomFr;

    private Double scoreBrut;
    private Double scoreFinal;

    private Map<String, Double> scoresCriteres;
    private List<CritereNonEvalue> criteresNonEvalues;

    private Map<String, Double> scoresGroupes;
    private List<String> criteresBloquants;

    private double poidsTotalUtilise;
    private Integer classement;

    private double tauxCouverturePonderee;
    private Map<String, Double> tauxCouvertureGroupes;

    private List<String> criteresEliminatoiresInconnus;

    private String statutRecommandation;

    private String description;


    // ---- Constructeur principal (avec nomFr) ----

    public ResultatCulture(
            String codeCulture,
            String nomFr,
            Double scoreBrut,
            Double scoreFinal,
            Map<String, Double> scoresCriteres,
            List<CritereNonEvalue> criteresNonEvalues,
            Map<String, Double> scoresGroupes,
            List<String> criteresBloquants,
            double poidsTotalUtilise,
            double tauxCouverturePonderee,
            Map<String, Double> tauxCouvertureGroupes,
            List<String> criteresEliminatoiresInconnus,
            String statutRecommandation) {

        this.codeCulture = codeCulture;
        this.nomFr = nomFr;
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
        this.tauxCouverturePonderee = tauxCouverturePonderee;

        this.tauxCouvertureGroupes = tauxCouvertureGroupes == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(tauxCouvertureGroupes);

        this.criteresEliminatoiresInconnus =
                criteresEliminatoiresInconnus == null
                        ? new ArrayList<>()
                        : new ArrayList<>(criteresEliminatoiresInconnus);

        this.statutRecommandation = statutRecommandation;
    }

    // ---- Constructeur rétro-compatible (sans nomFr) ----

    public ResultatCulture(
            String codeCulture,
            Double scoreBrut,
            Double scoreFinal,
            Map<String, Double> scoresCriteres,
            List<CritereNonEvalue> criteresNonEvalues,
            Map<String, Double> scoresGroupes,
            List<String> criteresBloquants,
            double poidsTotalUtilise,
            double tauxCouverturePonderee,
            Map<String, Double> tauxCouvertureGroupes,
            List<String> criteresEliminatoiresInconnus,
            String statutRecommandation) {

        this(
                codeCulture,
                null,
                scoreBrut,
                scoreFinal,
                scoresCriteres,
                criteresNonEvalues,
                scoresGroupes,
                criteresBloquants,
                poidsTotalUtilise,
                tauxCouverturePonderee,
                tauxCouvertureGroupes,
                criteresEliminatoiresInconnus,
                statutRecommandation
        );
    }

    // ---- Getters ----

    public String getCodeCulture() {
        return codeCulture;
    }

    public String getNomFr() {
        return nomFr;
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

    public double getTauxCouverturePonderee() {
        return tauxCouverturePonderee;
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

    public String getDescription() {
         return description; 
    }

    public void setDescription(String description) {
        this.description = description;
    }


    // ---- equals / hashCode / toString ----

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResultatCulture)) return false;
        ResultatCulture that = (ResultatCulture) o;
        return Double.compare(that.poidsTotalUtilise, poidsTotalUtilise) == 0
                && Double.compare(that.tauxCouverturePonderee,
                        tauxCouverturePonderee) == 0
                && Objects.equals(codeCulture, that.codeCulture)
                && Objects.equals(nomFr, that.nomFr)
                && Objects.equals(scoreBrut, that.scoreBrut)
                && Objects.equals(scoreFinal, that.scoreFinal)
                && Objects.equals(scoresCriteres, that.scoresCriteres)
                && Objects.equals(criteresNonEvalues, that.criteresNonEvalues)
                && Objects.equals(scoresGroupes, that.scoresGroupes)
                && Objects.equals(criteresBloquants, that.criteresBloquants)
                && Objects.equals(classement, that.classement)
                && Objects.equals(tauxCouvertureGroupes, that.tauxCouvertureGroupes)
                && Objects.equals(criteresEliminatoiresInconnus,
                        that.criteresEliminatoiresInconnus)
                && Objects.equals(statutRecommandation, that.statutRecommandation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                codeCulture, nomFr, scoreBrut, scoreFinal,
                scoresCriteres, criteresNonEvalues, scoresGroupes,
                criteresBloquants, poidsTotalUtilise, classement,
                tauxCouverturePonderee, tauxCouvertureGroupes,
                criteresEliminatoiresInconnus, statutRecommandation
        );
    }

    public double getScoreConfiance() {
        return tauxCouverturePonderee * 100.0;
    }

    @Override
    public String toString() {
        return "ResultatCulture{" +
                "code='" + codeCulture + '\'' +
                ", nomFr='" + nomFr + '\'' +
                ", scoreFinal=" + scoreFinal +
                ", statut='" + statutRecommandation + '\'' +
                ", classement=" + classement +
                ", tauxCouverturePonderee=" + tauxCouverturePonderee +
                '}';
    }
}