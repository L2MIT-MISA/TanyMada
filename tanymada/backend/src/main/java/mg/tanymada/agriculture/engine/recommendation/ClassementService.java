package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.List;

public class ClassementService {

    public ResultatClassement rankCultures(
            List<ResultatCulture> resultatsCultures,
            int limite) {

        if (limite < 1) {
            throw new IllegalArgumentException(
                    "La limite doit être supérieure à zéro."
            );
        }

        List<ResultatCulture> culturesEvaluees = new ArrayList<>();
        List<ResultatCulture> culturesNonEvaluees = new ArrayList<>();

        // 1. Séparer les cultures évaluables des autres.
        for (ResultatCulture resultat : resultatsCultures) {

            if (resultat.getScoreFinal() == null) {
                culturesNonEvaluees.add(resultat);
            } else {
                culturesEvaluees.add(resultat);
            }
        }

        // 2. Classer les cultures par score décroissant.
        // Le tri par insertion conserve l'ordre initial en cas d'égalité.
        for (int i = 1; i < culturesEvaluees.size(); i++) {

            ResultatCulture element = culturesEvaluees.get(i);
            int j = i - 1;

            while (j >= 0
                    && culturesEvaluees.get(j).getScoreFinal()
                            < element.getScoreFinal()) {

                culturesEvaluees.set(j + 1, culturesEvaluees.get(j));
                j--;
            }

            culturesEvaluees.set(j + 1, element);
        }

        // 3. Attribuer les positions.
        for (int i = 0; i < culturesEvaluees.size(); i++) {
            culturesEvaluees.get(i).setClassement(i + 1);
        }

        // 4. Sélectionner les meilleures cultures.
        List<ResultatCulture> recommandations = new ArrayList<>();

        int nombreRecommandations = Math.min(
                limite,
                culturesEvaluees.size()
        );

        for (int i = 0; i < nombreRecommandations; i++) {
            recommandations.add(culturesEvaluees.get(i));
        }

        return new ResultatClassement(
                culturesEvaluees,
                recommandations,
                culturesNonEvaluees
        );
    }
}