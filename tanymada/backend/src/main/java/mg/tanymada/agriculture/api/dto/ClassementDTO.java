package mg.tanymada.agriculture.api.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * Version allégée de ResultatClassement pour l'API.
 * <p>
 * Contient :
 * - recommandations (cultures RECOMMANDABLE)
 * - aConfirmer (cultures A_CONFIRMER)
 * - nonEvaluees (cultures non évaluées)
 * - nombreTotalEvaluees (compteur global)
 * <p>
 * Chaque culture expose : code, nomFr, scoreFinal, scoreConfiance,
 * statut, classement, facteurs limitants, critères non évalués,
 * scores par groupe.
 */
public class ClassementDTO {

    private List<CultureResultatDTO> recommandations;
    private List<CultureResultatDTO> aConfirmer;
    private List<CultureResultatDTO> nonEvaluees;
    private int nombreTotalEvaluees;
    private String description;
    private List<String> conseils;



    public ClassementDTO() {
        this.recommandations = new ArrayList<>();
        this.aConfirmer = new ArrayList<>();
        this.nonEvaluees = new ArrayList<>();
    }

    public List<CultureResultatDTO> getRecommandations() {
        return recommandations;
    }

    public void setRecommandations(List<CultureResultatDTO> recommandations) {
        this.recommandations = recommandations == null
                ? new ArrayList<>() : recommandations;
    }

    @JsonProperty("aConfirmer")
    public List<CultureResultatDTO> getAConfirmer() {
        return aConfirmer;
    }

    @JsonProperty("aConfirmer")
    public void setAConfirmer(List<CultureResultatDTO> aConfirmer) {
        this.aConfirmer = aConfirmer == null
                ? new ArrayList<>() : aConfirmer;
    }

    public List<CultureResultatDTO> getNonEvaluees() {
        return nonEvaluees;
    }

    public void setNonEvaluees(List<CultureResultatDTO> nonEvaluees) {
        this.nonEvaluees = nonEvaluees == null
                ? new ArrayList<>() : nonEvaluees;
    }

    public int getNombreTotalEvaluees() {
        return nombreTotalEvaluees;
    }

    public void setNombreTotalEvaluees(int nombreTotalEvaluees) {
        this.nombreTotalEvaluees = nombreTotalEvaluees;
    }

    public String getDescription() 
    {
         return description; 
    }

    public void setDescription(String description) 
    {
         this.description = description;
    }


    public List<String> getConseils() { 
        return conseils; 
    }
    
    public void setConseils(List<String> conseils) {
        this.conseils = conseils == null
            ? new ArrayList<>() : conseils;
    }

    // ================================================================
    // DTO imbriqué
    // ================================================================

    public static class CultureResultatDTO {

        private String codeCulture;
        private String nomFr;

        /** Score de compatibilité agronomique (0-100). */
        private Double scoreFinal;

        /**
         * Score de confiance (0-100) = fiabilité des données.
         * 100 = toutes les mesures sont disponibles.
         * 60  = 60 % du poids des groupes est couvert.
         */
        private Double scoreConfiance;

        private Integer classement;
        private String statutRecommandation;

        /** Critères avec score < 0.7 (facteurs limitants). */
        private List<String> facteursLimitants;

        /** Critères attendus mais non évalués (donnée manquante). */
        private List<String> criteresNonEvalues;

        /** Critères bloquants (éliminatoires à 0). */
        private List<String> criteresBloquants;

        /** Score par groupe (climat, sol, relief). */
        private Map<String, Double> scoresGroupes;

        public CultureResultatDTO() {
            this.facteursLimitants = new ArrayList<>();
            this.criteresNonEvalues = new ArrayList<>();
            this.criteresBloquants = new ArrayList<>();
            this.scoresGroupes = new LinkedHashMap<>();
        }

        public String getCodeCulture() {
            return codeCulture;
        }

        public void setCodeCulture(String codeCulture) {
            this.codeCulture = codeCulture;
        }

        public String getNomFr() {
            return nomFr;
        }

        public void setNomFr(String nomFr) {
            this.nomFr = nomFr;
        }

        public Double getScoreFinal() {
            return scoreFinal;
        }

        public void setScoreFinal(Double scoreFinal) {
            this.scoreFinal = scoreFinal;
        }

        public Double getScoreConfiance() {
            return scoreConfiance;
        }

        public void setScoreConfiance(Double scoreConfiance) {
            this.scoreConfiance = scoreConfiance;
        }

        public Integer getClassement() {
            return classement;
        }

        public void setClassement(Integer classement) {
            this.classement = classement;
        }

        public String getStatutRecommandation() {
            return statutRecommandation;
        }

        public void setStatutRecommandation(String statutRecommandation) {
            this.statutRecommandation = statutRecommandation;
        }

        public List<String> getFacteursLimitants() {
            return facteursLimitants;
        }

        public void setFacteursLimitants(List<String> facteursLimitants) {
            this.facteursLimitants = facteursLimitants == null
                    ? new ArrayList<>() : facteursLimitants;
        }

        public List<String> getCriteresNonEvalues() {
            return criteresNonEvalues;
        }

        public void setCriteresNonEvalues(List<String> criteresNonEvalues) {
            this.criteresNonEvalues = criteresNonEvalues == null
                    ? new ArrayList<>() : criteresNonEvalues;
        }

        public List<String> getCriteresBloquants() {
            return criteresBloquants;
        }

        public void setCriteresBloquants(List<String> criteresBloquants) {
            this.criteresBloquants = criteresBloquants == null
                    ? new ArrayList<>() : criteresBloquants;
        }

        public Map<String, Double> getScoresGroupes() {
            return scoresGroupes;
        }

        public void setScoresGroupes(Map<String, Double> scoresGroupes) {
            this.scoresGroupes = scoresGroupes == null
                    ? new LinkedHashMap<>() : scoresGroupes;
        }
    }
}