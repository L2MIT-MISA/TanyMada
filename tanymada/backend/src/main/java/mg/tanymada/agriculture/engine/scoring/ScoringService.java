package mg.tanymada.agriculture.engine.scoring;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mg.tanymada.agriculture.models.catalogue.GroupeCriteres;
import mg.tanymada.agriculture.models.catalogue.ExigenceCulture;
import mg.tanymada.agriculture.models.catalogue.ExigenceTexture;
import mg.tanymada.agriculture.engine.recommendation.TextureService ;



public class ScoringService {


    private final TextureService textureService = new TextureService();

    /*
     * Calcule la compatibilité d'une valeur avec une plage agronomique.
     */
    public double scoringTrapezoidal(
            double valeur,
            double a,
            double b,
            double c,
            double d) {

        if (!Double.isFinite(valeur)
                || !Double.isFinite(a)
                || !Double.isFinite(b)
                || !Double.isFinite(c)
                || !Double.isFinite(d)) {

            throw new IllegalArgumentException(
                    "Toutes les valeurs doivent être finies."
            );
        }

        if (!(a <= b && b <= c && c <= d)) {
            throw new IllegalArgumentException(
                    "Les bornes doivent respecter a <= b <= c <= d."
            );
        }

        if (valeur < a || valeur > d) {
            return 0.0;
        }

        if (valeur >= b && valeur <= c) {
            return 1.0;
        }

        if (valeur < b) {
            if (b == a) {
                return 1.0;
            }

            return borner((valeur - a) / (b - a));
        }

        if (valeur > c) {
            if (d == c) {
                return 1.0;
            }

            return borner((d - valeur) / (d - c));
        }

        return 0.0;
    }

    /*
     * Signature historique conservée pour les anciens appels.
     */
    public ResultatScoring scoringCulture(
            Map<String, Double> scoresCriteres,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires) {

        Map<String, Double> scores = scoresCriteres == null
                ? new LinkedHashMap<>()
                : scoresCriteres;

        ResultatCriteres resultatCriteres =
                new ResultatCriteres(
                        scores,
                        new ArrayList<>(),
                        scores.keySet()
                );

        return scoringCulture(
                resultatCriteres,
                groupesCriteres,
                criteresEliminatoires
        );
    }

    /*
     * Nouvelle version interne prenant en compte les critères absents.
     */
    public ResultatScoring scoringCulture(
            ResultatCriteres resultatCriteres,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires) {

        if (resultatCriteres == null) {
            throw new IllegalArgumentException(
                    "Le résultat des critères est absent."
            );
        }

        if (groupesCriteres == null || groupesCriteres.isEmpty()) {
            throw new IllegalArgumentException(
                    "Les groupes de critères sont absents."
            );
        }

        Map<String, Double> scoresCriteres =
                resultatCriteres.getScoresCriteres();

        Set<String> criteresAttendus =
                resultatCriteres.getCriteresAttendus();

        Set<String> eliminatoires = criteresEliminatoires == null
                ? new LinkedHashSet<>()
                : criteresEliminatoires;

        verifierScores(scoresCriteres);
        verifierCriteresAttendus(criteresAttendus, scoresCriteres);

        Map<String, Double> scoresGroupes = new LinkedHashMap<>();
        Map<String, Double> tauxCouvertureGroupes =
                new LinkedHashMap<>();

        List<String> criteresBloquants = new ArrayList<>();
        List<String> criteresEliminatoiresInconnus =
                new ArrayList<>();

        /*
         * 1. Identifier les critères éliminatoires bloquants
         * et ceux dont l'état reste inconnu.
         */
        for (String code : eliminatoires) {

            if (code == null || code.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Un critère éliminatoire possède un code invalide."
                );
            }

            if (!criteresAttendus.contains(code)) {
                continue;
            }

            if (!scoresCriteres.containsKey(code)) {
                criteresEliminatoiresInconnus.add(code);
                continue;
            }

            if (scoresCriteres.get(code) == 0.0) {
                criteresBloquants.add(code);
            }
        }

        /*
         * 2. Vérifier l'organisation des critères dans les groupes.
         */
        Map<String, String> groupeParCritere = new LinkedHashMap<>();

        double poidsTotalTheorique = 0.0;
        double poidsTotalUtilise = 0.0;
        double sommePonderee = 0.0;

        for (Map.Entry<String, GroupeCriteres> entree
                : groupesCriteres.entrySet()) {

            String nomGroupe = entree.getKey();
            GroupeCriteres groupe = entree.getValue();

            if (nomGroupe == null || nomGroupe.trim().isEmpty()
                    || groupe == null
                    || groupe.getPoids() == null
                    || groupe.getCriteres() == null) {

                throw new IllegalArgumentException(
                        "Configuration invalide du groupe : " + nomGroupe
                );
            }

            double poids = groupe.getPoids().doubleValue();

            if (!Double.isFinite(poids) || poids <= 0) {
                throw new IllegalArgumentException(
                        "Le poids de " + nomGroupe
                                + " doit être positif et fini."
                );
            }

            int nombreAttendus = 0;
            int nombreEvalues = 0;
            double sommeScores = 0.0;

            Set<String> criteresDuGroupe = new LinkedHashSet<>();

            for (String code : groupe.getCriteres()) {

                if (code == null || code.trim().isEmpty()) {
                    throw new IllegalArgumentException(
                            "Critère invalide dans le groupe : " + nomGroupe
                    );
                }

                if (!criteresDuGroupe.add(code)) {
                    throw new IllegalArgumentException(
                            "Critère dupliqué dans le groupe "
                                    + nomGroupe + " : " + code
                    );
                }

                if (criteresAttendus.contains(code)) {

                    String ancienGroupe = groupeParCritere.putIfAbsent(
                            code,
                            nomGroupe
                    );

                    if (ancienGroupe != null) {
                        throw new IllegalArgumentException(
                                "Le critère " + code
                                        + " appartient à plusieurs groupes : "
                                        + ancienGroupe + " et " + nomGroupe
                        );
                    }

                    nombreAttendus++;

                    if (scoresCriteres.containsKey(code)) {
                        nombreEvalues++;
                        sommeScores += scoresCriteres.get(code);
                    }
                }
            }

            /*
             * Les groupes sans critère attendu pour cette culture
             * ne participent pas à son évaluation.
             */
            if (nombreAttendus == 0) {
                continue;
            }

            poidsTotalTheorique += poids;

            double couvertureGroupe =
                    (double) nombreEvalues / nombreAttendus;

            tauxCouvertureGroupes.put(
                    nomGroupe,
                    arrondir(couvertureGroupe, 4)
            );

            if (nombreEvalues == 0) {
                continue;
            }

            double scoreGroupe = sommeScores / nombreEvalues;

            /*
             * Le poids réellement utilisé est proportionnel
             * à la couverture du groupe.
             */
            double poidsEffectif = poids * couvertureGroupe;

            scoresGroupes.put(
                    nomGroupe,
                    arrondir(scoreGroupe * 100, 2)
            );

            sommePonderee += scoreGroupe * poidsEffectif;
            poidsTotalUtilise += poidsEffectif;
        }

        /*
         * 3. Vérifier que tous les critères attendus
         * appartiennent à un groupe.
         */
        for (String code : criteresAttendus) {

            if (!groupeParCritere.containsKey(code)) {
                throw new IllegalStateException(
                        "Le critère " + code
                                + " n'appartient à aucun groupe de critères."
                );
            }
        }

        /*
         * 4. Calculer la couverture globale.
         */
        double tauxCouverture = poidsTotalTheorique == 0
                ? 0.0
                : poidsTotalUtilise / poidsTotalTheorique;

        /*
         * 5. Aucun critère disponible.
         */
        if (poidsTotalUtilise == 0.0) {

            return new ResultatScoring(
                    null,
                    null,
                    new LinkedHashMap<>(),
                    criteresBloquants,
                    0.0,
                    0.0,
                    tauxCouvertureGroupes,
                    criteresEliminatoiresInconnus
            );
        }

        /*
         * 6. Calcul du score brut et du score final.
         */
        double scoreBrut = sommePonderee / poidsTotalUtilise;

        double scoreFinal = scoreBrut;

        /*
         * Un blocage confirmé plafonne le score.
         * Une donnée absente ne provoque pas ce plafonnement.
         */
        if (!criteresBloquants.isEmpty()) {
            scoreFinal = Math.min(scoreBrut, 0.20);
        }

        return new ResultatScoring(
                arrondir(scoreBrut * 100, 2),
                arrondir(scoreFinal * 100, 2),
                scoresGroupes,
                criteresBloquants,
                arrondir(poidsTotalUtilise, 4),
                arrondir(tauxCouverture, 4),
                tauxCouvertureGroupes,
                criteresEliminatoiresInconnus
        );
    }

    /*
     * Calcule la compatibilité de chaque mesure avec
     * les exigences agronomiques d'une culture.
     */
    public ResultatCriteres scoringCriteres(
            Map<String, Double> mesuresTerrain,
            Map<String, ExigenceCulture> exigencesCulture) {

        if (mesuresTerrain == null) {
            throw new IllegalArgumentException(
                    "Les mesures du terrain sont absentes."
            );
        }

        if (exigencesCulture == null || exigencesCulture.isEmpty()) {
            throw new IllegalArgumentException(
                    "Les exigences de la culture sont absentes."
            );
        }

        Map<String, Double> scoresCriteres = new LinkedHashMap<>();

        List<CritereNonEvalue> criteresNonEvalues =
                new ArrayList<>();

        Set<String> criteresAttendus =
                new LinkedHashSet<>(exigencesCulture.keySet());

        for (String codeCritere : criteresAttendus) {

            if (codeCritere == null || codeCritere.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Un critère possède un code invalide."
                );
            }

            ExigenceCulture exigence =
                    exigencesCulture.get(codeCritere);

            if (exigence == null
                    || exigence.getBorneA() == null
                    || exigence.getBorneB() == null
                    || exigence.getBorneC() == null
                    || exigence.getBorneD() == null) {

                throw new IllegalArgumentException(
                        "Bornes incomplètes pour le critère : "
                                + codeCritere
                );
            }

            Double mesure = mesuresTerrain.get(codeCritere);

            if (mesure == null) {

                criteresNonEvalues.add(
                        new CritereNonEvalue(
                                codeCritere,
                                "MESURE_ABSENTE"
                        )
                );

                continue;
            }

            if (!Double.isFinite(mesure)) {
                throw new IllegalArgumentException(
                        "Mesure non finie pour le critère : "
                                + codeCritere
                );
            }

            double score = scoringTrapezoidal(
                    mesure,
                    exigence.getBorneA().doubleValue(),
                    exigence.getBorneB().doubleValue(),
                    exigence.getBorneC().doubleValue(),
                    exigence.getBorneD().doubleValue()
            );

            scoresCriteres.put(codeCritere, score);
        }

        return new ResultatCriteres(
                scoresCriteres,
                criteresNonEvalues,
                criteresAttendus
        );
    }


    public ResultatCriteres scoringCriteres(
        Map<String, Double> mesuresTerrain,
        Map<String, ExigenceCulture> exigencesCulture,
        String textureTerrain,
        List<ExigenceTexture> exigencesTexture) {

        ResultatCriteres resultatNumerique =
                scoringCriteres(mesuresTerrain, exigencesCulture);

        Map<String, Double> scores =
                new LinkedHashMap<>(
                        resultatNumerique.getScoresCriteres()
                );

        List<CritereNonEvalue> nonEvalues =
                new ArrayList<>(
                        resultatNumerique.getCriteresNonEvalues()
                );

        Set<String> attendus =
                new LinkedHashSet<>(
                        resultatNumerique.getCriteresAttendus()
                );

        // texture_sol devient un critère attendu.
        attendus.add("texture_sol");

        String compatibilite = textureService.evaluerCompatibiliteTexture(
                textureTerrain,
                exigencesTexture
        );

        switch (compatibilite) {

            case "OPTIMALE":
                scores.put("texture_sol", 1.0);
                break;

            case "TOLEREE":
                scores.put("texture_sol", 0.5);
                break;

            case "NON_REPERTORIEE":
                scores.put("texture_sol", 0.0);
                break;

            default:
                nonEvalues.add(
                        new CritereNonEvalue(
                                "texture_sol",
                                "TEXTURE_INCONNUE"
                        )
                );
                break;
        }

        return new ResultatCriteres(
                scores,
                nonEvalues,
                attendus
        );
    }

    private void verifierScores(Map<String, Double> scores) {

        for (Map.Entry<String, Double> entree : scores.entrySet()) {

            String code = entree.getKey();
            Double score = entree.getValue();

            if (code == null || code.trim().isEmpty()
                    || score == null
                    || !Double.isFinite(score)
                    || score < 0
                    || score > 1) {

                throw new IllegalArgumentException(
                        "Score invalide pour le critère : " + code
                );
            }
        }
    }

    private void verifierCriteresAttendus(
            Set<String> criteresAttendus,
            Map<String, Double> scores) {

        if (criteresAttendus == null || criteresAttendus.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucun critère attendu pour cette culture."
            );
        }

        if (!criteresAttendus.containsAll(scores.keySet())) {
            throw new IllegalArgumentException(
                    "Un score existe pour un critère non attendu."
            );
        }
    }

    private double borner(double valeur) {
        return Math.max(0.0, Math.min(1.0, valeur));
    }

    private double arrondir(double valeur, int decimales) {

        double facteur = Math.pow(10, decimales);

        return Math.round(valeur * facteur) / facteur;
    }
}