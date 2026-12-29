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

    private ScoringService scoringService;
    private ClassementService classementService;

    public EvaluationService() {
        this.scoringService = new ScoringService();
        this.classementService = new ClassementService();
    }

    /*
     * Évalue une seule culture selon les caractéristiques du terrain.
     */
    public ResultatCulture evaluateCrop(
            String codeCulture,
            Map<String, Double> mesuresTerrain,
            Map<String, ExigenceCulture> exigencesCulture,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires) {

        // 1. Calculer les scores individuels.
        ResultatCriteres resultatCriteres =
                scoringService.scoringCriteres(
                        mesuresTerrain,
                        exigencesCulture
                );

        Map<String, Double> scoresCriteres =
                resultatCriteres.getScoresCriteres();

        // 2. Calculer le score global.
        ResultatScoring resultatGlobal =
                scoringService.scoringCulture(
                        scoresCriteres,
                        groupesCriteres,
                        criteresEliminatoires
                );

        // 3. Construire le résultat complet.
        return new ResultatCulture(
                codeCulture,
                resultatGlobal.getScoreBrut(),
                resultatGlobal.getScoreFinal(),
                scoresCriteres,
                resultatCriteres.getCriteresNonEvalues(),
                resultatGlobal.getScoresGroupes(),
                resultatGlobal.getCriteresBloquants(),
                resultatGlobal.getPoidsTotalUtilise()
        );
    }


    /*
     * Évalue toutes les cultures du catalogue
     * puis retourne le classement et les recommandations.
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

        List<ResultatCulture> resultatsCultures = new ArrayList<>();

        Set<String> codesCultures = new HashSet<>();

        // Parcourir toutes les cultures.
        for (Culture culture : cultures) {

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

            // Vérifier les doublons.
            if (codesCultures.contains(codeCulture)) {
                throw new IllegalArgumentException(
                        "Code de culture dupliqué : " + codeCulture
                );
            }

            codesCultures.add(codeCulture);

            // Transformer la liste des exigences en Map.
            Map<String, ExigenceCulture> exigencesCulture =
                    new LinkedHashMap<>();

            for (ExigenceCulture exigence : culture.getExigences()) {

                if (exigence == null || exigence.getCodeCritere() == null) {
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

            // Évaluer la culture.
            ResultatCulture resultat = evaluateCrop(
                    codeCulture,
                    mesuresTerrain,
                    exigencesCulture,
                    groupesCriteres,
                    criteresEliminatoires
            );

            resultatsCultures.add(resultat);
        }

        // Classer les résultats et sélectionner les recommandations.
        return classementService.rankCultures(
                resultatsCultures,
                limite
        );
    }
}