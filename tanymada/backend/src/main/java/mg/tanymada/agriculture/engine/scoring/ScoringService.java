package mg.tanymada.agriculture.engine.scoring;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mg.tanymada.agriculture.models.catalogue.GroupeCriteres;
import mg.tanymada.agriculture.models.catalogue.ExigenceCulture;

public class ScoringService {

    /*
     * Calcule la compatibilité d'une valeur
     * avec une plage agronomique.
     */
    public double scoringTrapezoidal(
            double valeur,
            double a,
            double b,
            double c,
            double d) {

        // Vérification des valeurs numériques.
        if (!Double.isFinite(valeur)
                || !Double.isFinite(a)
                || !Double.isFinite(b)
                || !Double.isFinite(c)
                || !Double.isFinite(d)) {

            throw new IllegalArgumentException(
                    "Toutes les valeurs doivent être finies."
            );
        }

        // Vérification de l'ordre des bornes.
        if (!(a <= b && b <= c && c <= d)) {
            throw new IllegalArgumentException(
                    "Les bornes doivent respecter a <= b <= c <= d."
            );
        }

        // En dehors des limites acceptables.
        if (valeur < a || valeur > d) {
            return 0.0;
        }

        // À l'intérieur de la plage optimale.
        if (valeur >= b && valeur <= c) {
            return 1.0;
        }

        // Progression entre la limite minimale et la plage optimale.
        if (valeur >= a && valeur < b) {
            return (valeur - a) / (b - a);
        }

        // Dégradation entre la plage optimale et la limite maximale.
        if (valeur > c && valeur <= d) {
            return (d - valeur) / (d - c);
        }

        return 0.0;
    }


    /*
     * Calcule le score global d'une culture.
     */
    public ResultatScoring scoringCulture(
            Map<String, Double> scoresCriteres,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires) {

        // 1. Vérifier les scores reçus.
        for (String code : scoresCriteres.keySet()) {

            Double score = scoresCriteres.get(code);

            if (score == null || !Double.isFinite(score)) {
                throw new IllegalArgumentException(
                        "Score invalide pour le critère : " + code
                );
            }

            if (score < 0 || score > 1) {
                throw new IllegalArgumentException(
                        "Le score de " + code + " doit être entre 0 et 1."
                );
            }
        }

        // 2. Calculer les scores de chaque groupe disponible.
        Map<String, Double> scoresGroupes = new LinkedHashMap<>();
        Map<String, BigDecimal> poidsGroupesUtilises = new LinkedHashMap<>();

        for (String nomGroupe : groupesCriteres.keySet()) {

            GroupeCriteres groupe = groupesCriteres.get(nomGroupe);

            BigDecimal poids = groupe.getPoids();
            List<String> criteres = groupe.getCriteres();

            if (poids == null) {
                throw new IllegalArgumentException(
                        "Poids invalide pour le groupe : " + nomGroupe
                );
            }

            if (poids.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Le poids de " + nomGroupe + " doit être positif."
                );
            }

            double sommeScores = 0;
            int nombreScores = 0;

            // Ignorer les critères dont le score est indisponible.
            for (String code : criteres) {

                if (scoresCriteres.containsKey(code)) {

                    sommeScores += scoresCriteres.get(code);
                    nombreScores++;
                }
            }

            // Aucun score disponible pour ce groupe.
            if (nombreScores == 0) {
                continue;
            }

            double scoreGroupe = sommeScores / nombreScores;

            scoresGroupes.put(nomGroupe, scoreGroupe);
            poidsGroupesUtilises.put(nomGroupe, poids);
        }

        // 3. Vérifier qu'au moins un groupe possède un score.
        if (scoresGroupes.isEmpty()) {

            return new ResultatScoring(
                    null,
                    null,
                    new LinkedHashMap<>(),
                    new ArrayList<>(),
                    0
            );
        }

        // 4. Calculer la moyenne pondérée des groupes disponibles.
        double poidsTotal = 0;
        double sommePonderee = 0;

        for (String nomGroupe : poidsGroupesUtilises.keySet()) {

            double poids = poidsGroupesUtilises.get(nomGroupe).doubleValue();
            double score = scoresGroupes.get(nomGroupe);

            sommePonderee += score * poids;
            poidsTotal += poids;
        }

        double scoreBrut = sommePonderee / poidsTotal;

        // 5. Identifier les critères éliminatoires non satisfaits.
        List<String> criteresBloquants = new ArrayList<>();

        for (String code : criteresEliminatoires) {

            if (scoresCriteres.containsKey(code)
                    && scoresCriteres.get(code) == 0.0) {

                criteresBloquants.add(code);
            }
        }

        // 6. Appliquer le plafonnement.
        double scoreFinal = scoreBrut;

        if (!criteresBloquants.isEmpty()) {
            scoreFinal = Math.min(scoreBrut, 0.20);
        }

        // 7. Convertir les scores des groupes en pourcentages.
        Map<String, Double> scoresGroupesPourcentage = new LinkedHashMap<>();

        for (String nomGroupe : scoresGroupes.keySet()) {

            double score = scoresGroupes.get(nomGroupe);

            scoresGroupesPourcentage.put(
                    nomGroupe,
                    arrondir(score * 100, 2)
            );
        }

        return new ResultatScoring(
                arrondir(scoreBrut * 100, 2),
                arrondir(scoreFinal * 100, 2),
                scoresGroupesPourcentage,
                criteresBloquants,
                arrondir(poidsTotal, 4)
        );
    }



    /*
    * Calcule la compatibilité de chaque mesure du terrain
    * avec les exigences d'une culture.
    */
    public ResultatCriteres scoringCriteres(
            Map<String, Double> mesuresTerrain,
            Map<String, ExigenceCulture> exigencesCulture) {

        Map<String, Double> scoresCriteres = new LinkedHashMap<>();

        List<CritereNonEvalue> criteresNonEvalues = new ArrayList<>();

        // Parcourir les exigences de la culture.
        for (String codeCritere : exigencesCulture.keySet()) {

            ExigenceCulture exigences = exigencesCulture.get(codeCritere);

            // Vérifier que les quatre bornes sont présentes.
            if (exigences == null
                    || exigences.getBorneA() == null
                    || exigences.getBorneB() == null
                    || exigences.getBorneC() == null
                    || exigences.getBorneD() == null) {

                throw new IllegalArgumentException(
                        "Bornes incomplètes pour le critère : " + codeCritere
                );
            }

            // Vérifier la disponibilité de la mesure.
            if (!mesuresTerrain.containsKey(codeCritere)
                    || mesuresTerrain.get(codeCritere) == null) {

                criteresNonEvalues.add(
                        new CritereNonEvalue(
                                codeCritere,
                                "MESURE_ABSENTE"
                        )
                );

                continue;
            }

            double valeur = mesuresTerrain.get(codeCritere);

            // Calculer la compatibilité avec les exigences.
            double score = scoringTrapezoidal(
                    valeur,
                    exigences.getBorneA().doubleValue(),
                    exigences.getBorneB().doubleValue(),
                    exigences.getBorneC().doubleValue(),
                    exigences.getBorneD().doubleValue()
            );

            scoresCriteres.put(codeCritere, score);
        }

        return new ResultatCriteres(
                scoresCriteres,
                criteresNonEvalues
        );
    }

    /*
     * Arrondit une valeur à un nombre de décimales donné.
     */
    private double arrondir(double valeur, int decimales) {

        double facteur = Math.pow(10, decimales);

        return Math.round(valeur * facteur) / facteur;
    }
}