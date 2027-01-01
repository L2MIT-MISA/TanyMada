package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mg.tanymada.agriculture.engine.scoring.CritereNonEvalue;
import mg.tanymada.agriculture.models.catalogue.ExigenceTexture;

public class RapportService {

    private TextureService textureService;

    public RapportService() {
        this.textureService = new TextureService();
    }

    /*
     * Interprète un score de compatibilité compris entre 0 et 1.
     */
    public String interpreterScoreCritere(Double score) {

        if (score == null) {
            return "NON_EVALUE";
        }

        if (!Double.isFinite(score)) {
            throw new IllegalArgumentException(
                    "Le score doit être un nombre fini."
            );
        }

        if (score < 0 || score > 1) {
            throw new IllegalArgumentException(
                    "Le score doit être compris entre 0 et 1."
            );
        }

        if (score == 0) {
            return "NULLE";
        }

        if (score < 0.4) {
            return "FAIBLE";
        }

        if (score < 0.7) {
            return "INTERMEDIAIRE";
        }

        if (score < 1) {
            return "ELEVEE";
        }

        return "OPTIMALE";
    }


    /*
     * Analyse les scores de chaque critère
     * et identifie les critères bloquants.
     */
    public Map<String, AnalyseCritere> analyserCriteres(
            Map<String, Double> scoresCriteres,
            Map<String, Boolean> criteresEliminatoires) {

        if (scoresCriteres == null) {
            throw new IllegalArgumentException(
                    "Les scores des critères sont absents."
            );
        }

        if (criteresEliminatoires == null) {
            throw new IllegalArgumentException(
                    "Les critères éliminatoires sont absents."
            );
        }

        Map<String, AnalyseCritere> analyse = new LinkedHashMap<>();

        for (String codeCritere : scoresCriteres.keySet()) {

            if (codeCritere == null || codeCritere.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Un code de critère est invalide."
                );
            }

            Double score = scoresCriteres.get(codeCritere);

            String interpretation = interpreterScoreCritere(score);

            Boolean eliminatoire = criteresEliminatoires.get(codeCritere);

            // Un critère absent de la configuration n'est pas éliminatoire.
            if (eliminatoire == null) {
                eliminatoire = false;
            }

           boolean bloquant = eliminatoire
                && score != null
                && score.doubleValue() == 0.0;

            analyse.put(
                    codeCritere,
                    new AnalyseCritere(
                            score,
                            interpretation,
                            eliminatoire,
                            bloquant
                    )
            );
        }

        return analyse;
    }


    /*
     * Construit le rapport agricole complet d'une culture.
     * Cette méthode ne recalcule aucun score.
     */
    public RapportCulture construireRapportCulture(
            ResultatCulture resultatCulture,
            Map<String, Boolean> criteresEliminatoires,
            String textureTerrain,
            List<ExigenceTexture> exigencesTexture) {

        if (resultatCulture == null) {
            throw new IllegalArgumentException(
                    "Le résultat de la culture est absent."
            );
        }

        String codeCulture = resultatCulture.getCodeCulture();

        if (codeCulture == null || codeCulture.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Le code de la culture est absent."
            );
        }

        Map<String, Double> scoresCriteres =
                resultatCulture.getScoresCriteres();

        Map<String, Double> scoresGroupes =
                resultatCulture.getScoresGroupes();

        if (scoresCriteres == null) {
            scoresCriteres = new LinkedHashMap<>();
        }

        if (scoresGroupes == null) {
            scoresGroupes = new LinkedHashMap<>();
        }

        List<CritereNonEvalue> criteresNonEvalues =
                resultatCulture.getCriteresNonEvalues();

        if (criteresNonEvalues == null) {
            criteresNonEvalues = new ArrayList<>();
        }

        // 1. Analyser les critères.
        Map<String, AnalyseCritere> analyseCriteres =
                analyserCriteres(
                        scoresCriteres,
                        criteresEliminatoires
                );

        // 2. Identifier les critères bloquants et les facteurs limitants.
        List<String> criteresBloquants = new ArrayList<>();
        List<String> facteursLimitants = new ArrayList<>();

        for (String code : analyseCriteres.keySet()) {

            AnalyseCritere analyse = analyseCriteres.get(code);

            if (analyse.isBloquant()) {
                criteresBloquants.add(code);
            }

            Double score = analyse.getScore();

            if (score != null && score < 0.7) {
                facteursLimitants.add(code);
            }
        }

        // 3. Déterminer le statut de l'évaluation.
        Double scoreFinal = resultatCulture.getScoreFinal();

        String statutEvaluation;

        if (scoreFinal == null) {
            statutEvaluation = "NON_EVALUABLE";
        } else if (!criteresBloquants.isEmpty()) {
            statutEvaluation = "BLOQUEE";
        } else {
            statutEvaluation = "EVALUEE";
        }

        // 4. Évaluer la compatibilité de texture.
        String compatibiliteTexture =
                textureService.evaluerCompatibiliteTexture(
                        textureTerrain,
                        exigencesTexture
                );

        // 5. Construire le rapport.
        return new RapportCulture(
                codeCulture,
                resultatCulture.getClassement(),
                resultatCulture.getScoreBrut(),
                scoreFinal,
                statutEvaluation,
                analyseCriteres,
                scoresGroupes,
                facteursLimitants,
                criteresBloquants,
                criteresNonEvalues,
                compatibiliteTexture,
                resultatCulture.getPoidsTotalUtilise()
        );
    }
}