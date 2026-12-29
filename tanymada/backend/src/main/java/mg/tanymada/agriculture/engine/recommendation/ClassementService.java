package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.List;

public class ClassementService {

    /*
     * Signature historique conservée.
     */
    public ResultatClassement rankCultures(
            List<ResultatCulture> resultatsCultures,
            int limite) {

        if (resultatsCultures == null) {
            throw new IllegalArgumentException(
                    "La liste des résultats est absente."
            );
        }

        if (limite < 1) {
            throw new IllegalArgumentException(
                    "La limite doit être supérieure à zéro."
            );
        }

        List<ResultatCulture> culturesEvaluees =
                new ArrayList<>();

        List<ResultatCulture> culturesNonEvaluees =
                new ArrayList<>();

        List<ResultatCulture> culturesAdmissibles =
                new ArrayList<>();

        List<ResultatCulture> culturesAConfirmer =
                new ArrayList<>();

        /*
         * 1. Séparer les résultats.
         */
        for (ResultatCulture resultat : resultatsCultures) {

            if (resultat == null) {
                throw new IllegalArgumentException(
                        "Un résultat de culture est absent."
                );
            }

            if (resultat.getScoreFinal() == null) {
                culturesNonEvaluees.add(resultat);
                continue;
            }

            culturesEvaluees.add(resultat);

            if (resultat.isRecommandable()) {
                culturesAdmissibles.add(resultat);

            } else if (ResultatCulture.STATUT_A_CONFIRMER.equals(
                    resultat.getStatutRecommandation())) {

                culturesAConfirmer.add(resultat);
            }
        }

        /*
         * 2. Trier le classement complet.
         */
        trierParScore(culturesEvaluees);

        /*
         * 3. Attribuer les rangs globaux.
         */
        for (int i = 0; i < culturesEvaluees.size(); i++) {
            culturesEvaluees.get(i).setClassement(i + 1);
        }

        /*
         * 4. Trier les cultures admissibles.
         */
        trierParScore(culturesAdmissibles);

        /*
         * 5. Sélectionner les recommandations confirmées.
         */
        List<ResultatCulture> recommandations =
                new ArrayList<>();

        int nombreRecommandations = Math.min(
                limite,
                culturesAdmissibles.size()
        );

        for (int i = 0; i < nombreRecommandations; i++) {
            recommandations.add(culturesAdmissibles.get(i));
        }

        return new ResultatClassement(
                culturesEvaluees,
                recommandations,
                culturesNonEvaluees,
                culturesAConfirmer
        );
    }

    /*
     * Tri stable par score final décroissant.
     */
    private void trierParScore(
            List<ResultatCulture> cultures) {

        for (int i = 1; i < cultures.size(); i++) {

            ResultatCulture element = cultures.get(i);
            int j = i - 1;

            while (j >= 0
                    && cultures.get(j).getScoreFinal()
                            < element.getScoreFinal()) {

                cultures.set(j + 1, cultures.get(j));
                j--;
            }

            cultures.set(j + 1, element);
        }
    }
}