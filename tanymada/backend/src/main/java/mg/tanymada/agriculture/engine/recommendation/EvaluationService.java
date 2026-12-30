package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mg.tanymada.agriculture.engine.scoring.*;
import mg.tanymada.agriculture.models.catalogue.*;


public class EvaluationService {

    private final ScoringService scoringService;
    private final ClassementService classementService;

    private static final double COUVERTURE_MINIMALE = 0.70;

    public EvaluationService() {
        this.scoringService = new ScoringService();
        this.classementService = new ClassementService();
    }

    /*
     * Évalue une seule culture.
     */
    public ResultatCulture evaluateCrop(
            String codeCulture,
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

        String statut = determinerStatut(
                resultatGlobal
        );

        return new ResultatCulture(
                codeCulture,
                resultatGlobal.getScoreBrut(),
                resultatGlobal.getScoreFinal(),
                resultatCriteres.getScoresCriteres(),
                resultatCriteres.getCriteresNonEvalues(),
                resultatGlobal.getScoresGroupes(),
                resultatGlobal.getCriteresBloquants(),
                resultatGlobal.getPoidsTotalUtilise(),
                resultatGlobal.getTauxCouverture(),
                resultatGlobal.getTauxCouvertureGroupes(),
                resultatGlobal.getCriteresEliminatoiresInconnus(),
                statut
        );
    }


    public ResultatCulture evaluateCrop(
        String codeCulture,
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

        // Ne plus utiliser l'ancien critère numérique argile.
        Map<String, ExigenceCulture> exigencesFiltrees =
                new LinkedHashMap<>();

        for (Map.Entry<String, ExigenceCulture> entree
                : exigencesCulture.entrySet()) {

            if (!"argile".equals(entree.getKey())) {
                exigencesFiltrees.put(
                        entree.getKey(),
                        entree.getValue()
                );
            }
        }

        ResultatCriteres resultatCriteres =
                scoringService.scoringCriteres(
                        mesuresTerrain,
                        exigencesFiltrees,
                        textureTerrain,
                        exigencesTexture
                );

        ResultatScoring resultatGlobal =
                scoringService.scoringCulture(
                        resultatCriteres,
                        groupesCriteres,
                        criteresEliminatoires
                );

        String statut = determinerStatut(resultatGlobal);

        return new ResultatCulture(
                codeCulture,
                resultatGlobal.getScoreBrut(),
                resultatGlobal.getScoreFinal(),
                resultatCriteres.getScoresCriteres(),
                resultatCriteres.getCriteresNonEvalues(),
                resultatGlobal.getScoresGroupes(),
                resultatGlobal.getCriteresBloquants(),
                resultatGlobal.getPoidsTotalUtilise(),
                resultatGlobal.getTauxCouverture(),
                resultatGlobal.getTauxCouvertureGroupes(),
                resultatGlobal.getCriteresEliminatoiresInconnus(),
                statut
        );
    }


    /*
     * Évalue toutes les cultures du catalogue.
     */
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

        List<ResultatCulture> resultatsCultures =
                new ArrayList<>();

        Set<String> codesCultures = new HashSet<>();

        for (Culture culture : cultures) {

            if (culture == null) {
                throw new IllegalArgumentException(
                        "Une culture du catalogue est invalide."
                );
            }

            String codeCulture = culture.getCode();

            if (codeCulture == null
                    || codeCulture.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Une culture ne possède pas de code."
                );
            }

            if (!codesCultures.add(codeCulture)) {
                throw new IllegalArgumentException(
                        "Code de culture dupliqué : " + codeCulture
                );
            }

            if (culture.getExigences() == null
                    || culture.getExigences().isEmpty()) {

                throw new IllegalArgumentException(
                        "Aucune exigence pour la culture : "
                                + codeCulture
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
                            "Critère dupliqué pour la culture : "
                                    + codeCritere
                    );
                }

                exigencesCulture.put(codeCritere, exigence);
            }

            ResultatCulture resultat = evaluateCrop(
                    codeCulture,
                    mesuresTerrain,
                    exigencesCulture,
                    groupesCriteres,
                    criteresEliminatoires
            );

            resultatsCultures.add(resultat);
        }

        return classementService.rankCultures(
                resultatsCultures,
                limite
        );
    }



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

        List<ResultatCulture> resultats = new ArrayList<>();

        for (Culture culture : cultures) {

            Map<String, ExigenceCulture> exigences =
                    new LinkedHashMap<>();

            for (ExigenceCulture exigence : culture.getExigences()) {
                exigences.put(
                        exigence.getCodeCritere(),
                        exigence
                );
            }

            List<ExigenceTexture> textures =
                    exigencesTextures == null
                            ? null
                            : exigencesTextures.get(culture.getCode());

            resultats.add(
                    evaluateCrop(
                            culture.getCode(),
                            mesuresTerrain,
                            exigences,
                            groupesCriteres,
                            criteresEliminatoires,
                            textureTerrain,
                            textures
                    )
            );
        }

        return classementService.rankCultures(
                resultats,
                limite
        );
    }

    /*
     * Détermine si la culture peut être recommandée.
     */
    private String determinerStatut(
            ResultatScoring resultat) {

        if (resultat.getScoreFinal() == null) {
            return ResultatCulture.STATUT_NON_EVALUE;
        }

        if (!resultat.getCriteresBloquants().isEmpty()) {
            return ResultatCulture.STATUT_BLOQUE;
        }

        if (!resultat.getCriteresEliminatoiresInconnus().isEmpty()) {
            return ResultatCulture.STATUT_A_CONFIRMER;
        }

        if (resultat.getTauxCouverture() < COUVERTURE_MINIMALE) {
            return ResultatCulture.STATUT_A_CONFIRMER;
        }

        return ResultatCulture.STATUT_RECOMMANDABLE;
    }
}