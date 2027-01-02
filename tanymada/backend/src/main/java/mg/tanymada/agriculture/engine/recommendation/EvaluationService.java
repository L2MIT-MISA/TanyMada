package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mg.tanymada.agriculture.engine.scoring.*;
import mg.tanymada.agriculture.models.catalogue.*;

public class EvaluationService {

    private final ScoringService scoringService;
    private final ClassementService classementService;

    /**
     * Seuil de couverture PONDÉRÉE en dessous duquel une culture
     * passe en statut A_CONFIRMER.
     * <p>
     * Attention : ce seuil s'applique au taux de couverture pondéré
     * (poids des groupes), pas au simple ratio critères évalués / attendus.
     */
    private static final double COUVERTURE_MINIMALE_PONDEREE = 0.70;

    public EvaluationService() {
        this.scoringService = new ScoringService();
        this.classementService = new ClassementService();
    }

    // ================================================================
    // 1. Factorisation : construction des exigences (BUG #1)
    // ================================================================

    /**
     * Construit la Map des exigences d'une culture.
     * Factorisé pour être partagé par les deux surcharges
     * d'evaluateAllCrops et garantir une validation identique.
     */
    private Map<String, ExigenceCulture> extraireExigences(
            Culture culture) {

        if (culture == null) {
            throw new IllegalArgumentException(
                    "Une culture du catalogue est invalide."
            );
        }

        String codeCulture = culture.getCode();

        if (codeCulture == null || codeCulture.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Une culture ne possède pas de code."
            );
        }

        if (culture.getExigences() == null
                || culture.getExigences().isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucune exigence pour la culture : " + codeCulture
            );
        }

        Map<String, ExigenceCulture> exigencesCulture =
                new LinkedHashMap<>();

        for (ExigenceCulture exigence : culture.getExigences()) {

            if (exigence == null
                    || exigence.getCodeCritere() == null
                    || exigence.getCodeCritere().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Une exigence est invalide pour la culture : "
                                + codeCulture
                );
            }

            String codeCritere = exigence.getCodeCritere();

            if (exigencesCulture.containsKey(codeCritere)) {
                throw new IllegalArgumentException(
                        "Critère dupliqué pour la culture " + codeCulture
                                + " : " + codeCritere
                );
            }

            exigencesCulture.put(codeCritere, exigence);
        }

        return exigencesCulture;
    }

    // ================================================================
    // 2. evaluateCrop (sans texture)
    // ================================================================

    public ResultatCulture evaluateCrop(
            String codeCulture,
            String nomFr,
            Map<String, Double> mesuresTerrain,
            Map<String, ExigenceCulture> exigencesCulture,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires) {

        if (codeCulture == null || codeCulture.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Le code de culture est obligatoire."
            );
        }

        ResultatCriteres resultatCriteres =
                scoringService.scoringCriteres(
                        mesuresTerrain,
                        exigencesCulture
                );

        ResultatScoring resultatGlobal =
                scoringService.scoringCulture(
                        resultatCriteres,
                        groupesCriteres,
                        criteresEliminatoires
                );

        return construireResultat(
                codeCulture,
                nomFr,
                resultatCriteres,
                resultatGlobal
        );
    }

    // ================================================================
    // 3. evaluateCrop (avec texture) — BUG #2 retiré
    // ================================================================

    /**
     * Version avec texture.
     * <p>
     * Le filtre "argile" a été retiré : le moteur ne connaît plus
     * les critères obsolètes. Si un critère doit être ignoré,
     * retirez-le du catalogue (BDD ou CSV).
     */
    public ResultatCulture evaluateCrop(
            String codeCulture,
            String nomFr,
            Map<String, Double> mesuresTerrain,
            Map<String, ExigenceCulture> exigencesCulture,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires,
            String textureTerrain,
            List<ExigenceTexture> exigencesTexture) {

        if (codeCulture == null || codeCulture.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Le code de culture est obligatoire."
            );
        }

        ResultatCriteres resultatCriteres =
                scoringService.scoringCriteres(
                        mesuresTerrain,
                        exigencesCulture,
                        textureTerrain,
                        exigencesTexture
                );

        ResultatScoring resultatGlobal =
                scoringService.scoringCulture(
                        resultatCriteres,
                        groupesCriteres,
                        criteresEliminatoires
                );

        return construireResultat(
                codeCulture,
                nomFr,
                resultatCriteres,
                resultatGlobal
        );
    }

    // ================================================================
    // 4. Factorisation du ResultatCulture
    // ================================================================

    private ResultatCulture construireResultat(
            String codeCulture,
            String nomFr,
            ResultatCriteres resultatCriteres,
            ResultatScoring resultatGlobal) {

        String statut = determinerStatut(resultatGlobal);

        return new ResultatCulture(
                codeCulture,
                nomFr,
                resultatGlobal.getScoreBrut(),
                resultatGlobal.getScoreFinal(),
                resultatCriteres.getScoresCriteres(),
                resultatCriteres.getCriteresNonEvalues(),
                resultatGlobal.getScoresGroupes(),
                resultatGlobal.getCriteresBloquants(),
                resultatGlobal.getPoidsTotalUtilise(),
                resultatGlobal.getTauxCouverturePonderee(),   // ← FIX
                resultatGlobal.getTauxCouvertureGroupes(),
                resultatGlobal.getCriteresEliminatoiresInconnus(),
                statut
        );
    }

    // ================================================================
    // 5. evaluateAllCrops (sans texture)
    // ================================================================

    public ResultatClassement evaluateAllCrops(
            Map<String, Double> mesuresTerrain,
            List<Culture> cultures,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires,
            int limite) {

        if (cultures == null) {
            throw new IllegalArgumentException(
                    "Le catalogue des cultures est absent."
            );
        }

        if (limite < 1) {
            throw new IllegalArgumentException(
                    "La limite de recommandations doit être positive."
            );
        }

        Set<String> codesCultures = new HashSet<>();
        List<ResultatCulture> resultatsCultures = new ArrayList<>();

        for (Culture culture : cultures) {

            if (culture == null) {
                throw new IllegalArgumentException(
                        "Une culture du catalogue est invalide."
                );
            }

            String codeCulture = culture.getCode();

            if (!codesCultures.add(codeCulture)) {
                throw new IllegalArgumentException(
                        "Code de culture dupliqué : " + codeCulture
                );
            }

            Map<String, ExigenceCulture> exigencesCulture =
                    extraireExigences(culture);

            resultatsCultures.add(
                evaluateCrop(
                    codeCulture,
                    culture.getNomFr(),
                    mesuresTerrain,
                    exigencesCulture,
                    groupesCriteres,
                    criteresEliminatoires
                )
            );
        }

        return classementService.rankCultures(
                resultatsCultures,
                limite
        );
    }

    // ================================================================
    // 6. evaluateAllCrops (avec texture) — BUG #1 corrigé
    // ================================================================

    public ResultatClassement evaluateAllCrops(
            Map<String, Double> mesuresTerrain,
            List<Culture> cultures,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires,
            Map<String, List<ExigenceTexture>> exigencesTextures,
            String textureTerrain,
            int limite) {

        if (cultures == null || cultures.isEmpty()) {
            throw new IllegalArgumentException(
                    "Le catalogue des cultures est absent."
            );
        }

        if (limite < 1) {
            throw new IllegalArgumentException(
                    "La limite de recommandations doit être positive."
            );
        }

        Set<String> codesCultures = new HashSet<>();
        List<ResultatCulture> resultats = new ArrayList<>();

        for (Culture culture : cultures) {

            if (culture == null) {
                throw new IllegalArgumentException(
                        "Une culture du catalogue est invalide."
                );
            }

            String codeCulture = culture.getCode();

            if (!codesCultures.add(codeCulture)) {
                throw new IllegalArgumentException(
                        "Code de culture dupliqué : " + codeCulture
                );
            }

            Map<String, ExigenceCulture> exigences =
                    extraireExigences(culture);

            List<ExigenceTexture> textures =
                    exigencesTextures == null
                            ? null
                            : exigencesTextures.get(codeCulture);

            resultats.add(
                evaluateCrop(
                    codeCulture,
                    culture.getNomFr(),
                    mesuresTerrain,
                    exigences,
                    groupesCriteres,
                    criteresEliminatoires,
                    textureTerrain,
                    textures
                )
            );
        }

        return classementService.rankCultures(resultats, limite);
    }

    // ================================================================
    // 7. determinerStatut — seuil pondéré
    // ================================================================

    private String determinerStatut(ResultatScoring resultat) {

        if (resultat.getScoreFinal() == null) {
            return ResultatCulture.STATUT_NON_EVALUE;
        }

        if (!resultat.getCriteresBloquants().isEmpty()) {
            return ResultatCulture.STATUT_BLOQUE;
        }

        if (!resultat.getCriteresEliminatoiresInconnus().isEmpty()) {
            return ResultatCulture.STATUT_A_CONFIRMER;
        }

        // Ce taux est PONDÉRÉ par le poids des groupes.
        if (resultat.getTauxCouverturePonderee()        // ← FIX
                < COUVERTURE_MINIMALE_PONDEREE) {
            return ResultatCulture.STATUT_A_CONFIRMER;
        }

        return ResultatCulture.STATUT_RECOMMANDABLE;
    }
}