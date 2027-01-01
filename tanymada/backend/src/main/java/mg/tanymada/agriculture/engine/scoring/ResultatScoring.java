package mg.tanymada.agriculture.engine.scoring;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ResultatScoring {

    private Double scoreBrut;
    private Double scoreFinal;

    private Map<String, Double> scoresGroupes;
    private List<String> criteresBloquants;

    private double poidsTotalUtilise;

    /**
     * Taux de couverture PONDÉRÉ par le poids des groupes.
     * Voir aussi ResultatCriteres.getTauxCouverture() qui est
     * un simple ratio critères évalués / critères attendus.
     */
    private double tauxCouverturePonderee;

    private Map<String, Double> tauxCouvertureGroupes;

    private List<String> criteresEliminatoiresInconnus;

    public ResultatScoring(
            Double scoreBrut,
            Double scoreFinal,
            Map<String, Double> scoresGroupes,
            List<String> criteresBloquants,
            double poidsTotalUtilise) {

        this(
                scoreBrut,
                scoreFinal,
                scoresGroupes,
                criteresBloquants,
                poidsTotalUtilise,
                1.0,
                new LinkedHashMap<>(),
                new ArrayList<>()
        );
    }

    public ResultatScoring(
            Double scoreBrut,
            Double scoreFinal,
            Map<String, Double> scoresGroupes,
            List<String> criteresBloquants,
            double poidsTotalUtilise,
            double tauxCouverturePonderee,
            Map<String, Double> tauxCouvertureGroupes,
            List<String> criteresEliminatoiresInconnus) {

        this.scoreBrut = scoreBrut;
        this.scoreFinal = scoreFinal;

        this.scoresGroupes = scoresGroupes == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(scoresGroupes);

        this.criteresBloquants = criteresBloquants == null
                ? new ArrayList<>()
                : new ArrayList<>(criteresBloquants);

        this.poidsTotalUtilise = poidsTotalUtilise;
        this.tauxCouverturePonderee = tauxCouverturePonderee;

        this.tauxCouvertureGroupes = tauxCouvertureGroupes == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(tauxCouvertureGroupes);

        this.criteresEliminatoiresInconnus =
                criteresEliminatoiresInconnus == null
                        ? new ArrayList<>()
                        : new ArrayList<>(criteresEliminatoiresInconnus);
    }

    public Double getScoreBrut() {
        return scoreBrut;
    }

    public Double getScoreFinal() {
        return scoreFinal;
    }

    public Map<String, Double> getScoresGroupes() {
        return scoresGroupes;
    }

    public List<String> getCriteresBloquants() {
        return criteresBloquants;
    }

    public double getPoidsTotalUtilise() {
        return poidsTotalUtilise;
    }

    public double getTauxCouverturePonderee() {
        return tauxCouverturePonderee;
    }

    public Map<String, Double> getTauxCouvertureGroupes() {
        return tauxCouvertureGroupes;
    }

    public List<String> getCriteresEliminatoiresInconnus() {
        return criteresEliminatoiresInconnus;
    }
}