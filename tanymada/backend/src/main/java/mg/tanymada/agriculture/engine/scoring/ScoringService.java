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
import mg.tanymada.agriculture.engine.recommendation.TextureService;

public class ScoringService {

    /** Nom du critère de texture (convention). */
    private static final String CRITERE_TEXTURE = "texture_sol";

    /** Score final maximal si un critère éliminatoire est bloquant. */
    private static final double PLAFOND_BLOQUANT = 0.20;

    private final TextureService textureService = new TextureService();

    // ================================================================
    // 1. Scoring trapézoïdal
    // ================================================================

    /**
     * Calcule la compatibilité d'une valeur avec une plage agronomique.
     * <p>
     * Trapèze : optimal entre b et c, dégradation linéaire de a à b
     * et de c à d, nulle en dehors.
     * <p>
     * Cas dégénéré important (BUG altitude) : si {@code d == c}, on
     * considère la borne c comme éliminatoire stricte (au-delà de c,
     * score = 0.0). C'est la convention pour les critères dont seule
     * la borne haute est documentée (ex: altitude max).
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

        // valeur > c
        if (d == c) {
            // Cas dégénéré (ex: altitude max seule documentée).
            // Au-delà de c, la culture n'est plus adaptée.
            return 0.0;
        }
        return borner((d - valeur) / (d - c));
    }

    // ================================================================
    // 2. Scoring d'une culture (signature historique)
    // ================================================================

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

    // ================================================================
    // 3. Scoring d'une culture (version interne avec couverture)
    // ================================================================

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
        Map<String, Double> tauxCouvertureGroupes = new LinkedHashMap<>();

        List<String> criteresBloquants = new ArrayList<>();
        List<String> criteresEliminatoiresInconnus = new ArrayList<>();

        // 1. Identifier critères bloquants et éliminatoires inconnus.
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

            if (scoresCriteres.get(code).doubleValue() == 0.0) {
                criteresBloquants.add(code);
            }
        }

        // 2. Agréger par groupe.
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
                            code, nomGroupe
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
            double poidsEffectif = poids * couvertureGroupe;

            scoresGroupes.put(
                    nomGroupe,
                    arrondir(scoreGroupe * 100, 2)
            );

            sommePonderee += scoreGroupe * poidsEffectif;
            poidsTotalUtilise += poidsEffectif;
        }

        // 3. Vérifier que tous les critères attendus ont un groupe.
        for (String code : criteresAttendus) {
            if (!groupeParCritere.containsKey(code)) {
                throw new IllegalStateException(
                        "Le critère " + code
                                + " n'appartient à aucun groupe de critères."
                );
            }
        }

        // 4. Taux de couverture pondéré global.
        double tauxCouverturePonderee = poidsTotalTheorique == 0
                ? 0.0
                : poidsTotalUtilise / poidsTotalTheorique;

        // 5. Aucun critère évalué.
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

        // 6. Score brut et final.
        double scoreBrut = sommePonderee / poidsTotalUtilise;
        double scoreFinal = scoreBrut;

        if (!criteresBloquants.isEmpty()) {
            scoreFinal = Math.min(scoreBrut, PLAFOND_BLOQUANT);
        }

        return new ResultatScoring(
                arrondir(scoreBrut * 100, 2),
                arrondir(scoreFinal * 100, 2),
                scoresGroupes,
                criteresBloquants,
                arrondir(poidsTotalUtilise, 4),
                arrondir(tauxCouverturePonderee, 4),
                tauxCouvertureGroupes,
                criteresEliminatoiresInconnus
        );
    }

    // ================================================================
    // 4. Scoring des critères numériques (sans texture)
    // ================================================================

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
        List<CritereNonEvalue> criteresNonEvalues = new ArrayList<>();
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
                        new CritereNonEvalue(codeCritere, "MESURE_ABSENTE")
                );
                continue;
            }

            if (!Double.isFinite(mesure)) {
                throw new IllegalArgumentException(
                        "Mesure non finie pour le critère : " + codeCritere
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

    // ================================================================
    // 5. Scoring avec texture (BUG #3 et #5 corrigés)
    // ================================================================

    /**
     * Version avec texture.
     * <ul>
     *   <li>BUG #3 : si "texture_sol" existe déjà dans les exigences
     *       numériques (erreur de catalogue), il est retiré proprement.</li>
     *   <li>BUG #5 : "texture_sol" n'est ajouté à attendus que si
     *       la culture a des exigences texture documentées.</li>
     * </ul>
     */
    public ResultatCriteres scoringCriteres(
            Map<String, Double> mesuresTerrain,
            Map<String, ExigenceCulture> exigencesCulture,
            String textureTerrain,
            List<ExigenceTexture> exigencesTexture) {

        ResultatCriteres resultatNumerique =
                scoringCriteres(mesuresTerrain, exigencesCulture);

        Map<String, Double> scores =
                new LinkedHashMap<>(resultatNumerique.getScoresCriteres());

        List<CritereNonEvalue> nonEvalues =
                new ArrayList<>(resultatNumerique.getCriteresNonEvalues());

        Set<String> attendus =
                new LinkedHashSet<>(resultatNumerique.getCriteresAttendus());

        // BUG #3 : retirer toute trace de "texture_sol" déjà présente.
        boolean dejaPresent = scores.remove(CRITERE_TEXTURE) != null;
        dejaPresent |= attendus.remove(CRITERE_TEXTURE);
        dejaPresent |= nonEvalues.removeIf(
                c -> CRITERE_TEXTURE.equals(c.getCritere())
        );

        if (dejaPresent) {
            System.err.println(
                    "[ScoringService] 'texture_sol' déjà présent dans les "
                    + "exigences numériques : remplacé par l'évaluation texture."
            );
        }

        // BUG #5 : si la culture n'a AUCUNE exigence texture documentée,
        // le critère est ignoré (pas ajouté à attendus).
        if (exigencesTexture == null || exigencesTexture.isEmpty()) {
            return new ResultatCriteres(scores, nonEvalues, attendus);
        }

        attendus.add(CRITERE_TEXTURE);

        String compatibilite = textureService.evaluerCompatibiliteTexture(
                textureTerrain,
                exigencesTexture
        );

        switch (compatibilite) {
            case "OPTIMALE":
                scores.put(CRITERE_TEXTURE, 1.0);
                break;

            case "TOLEREE":
                scores.put(CRITERE_TEXTURE, 0.5);
                break;

            case "NON_REPERTORIEE":
                scores.put(CRITERE_TEXTURE, 0.0);
                break;

            default: // INCONNUE
                nonEvalues.add(
                        new CritereNonEvalue(
                                CRITERE_TEXTURE, "TEXTURE_INCONNUE"
                        )
                );
                break;
        }

        return new ResultatCriteres(scores, nonEvalues, attendus);
    }

    // ================================================================
    // 6. Validation
    // ================================================================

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