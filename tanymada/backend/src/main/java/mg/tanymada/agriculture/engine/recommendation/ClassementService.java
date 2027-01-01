package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClassementService {

    /**
     * Comparateur stable : score final décroissant.
     * Les null sont placés en fin (ne devraient jamais arriver ici
     * car filtrés en amont, mais sécurité).
     */
    private static final Comparator<ResultatCulture> PAR_SCORE_DESC =
            Comparator.comparingDouble(
                    (ResultatCulture r) -> r.getScoreFinal() == null
                            ? Double.NEGATIVE_INFINITY
                            : r.getScoreFinal()
            ).reversed();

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

        List<ResultatCulture> culturesEvaluees = new ArrayList<>();
        List<ResultatCulture> culturesNonEvaluees = new ArrayList<>();
        List<ResultatCulture> culturesAdmissibles = new ArrayList<>();
        List<ResultatCulture> culturesAConfirmer = new ArrayList<>();

        // 1. Séparer les résultats.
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

        // 2. Trier le classement complet (TimSort stable O(n log n)).
        culturesEvaluees.sort(PAR_SCORE_DESC);

        // 3. Attribuer les rangs globaux.
        for (int i = 0; i < culturesEvaluees.size(); i++) {
            culturesEvaluees.get(i).setClassement(i + 1);
        }

        // 4. Trier les cultures admissibles.
        culturesAdmissibles.sort(PAR_SCORE_DESC);

        // 5. Sélectionner les recommandations confirmées.
        List<ResultatCulture> recommandations = new ArrayList<>();
        int nombreRecommandations = Math.min(
                limite, culturesAdmissibles.size());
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
}