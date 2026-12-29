package mg.tanymada.agriculture.engine.recommendation;

import java.util.ArrayList;
import java.util.List;

public class ResultatClassement {

    private List<ResultatCulture> classementComplet;
    private List<ResultatCulture> recommandations;
    private List<ResultatCulture> culturesNonEvaluees;
    private List<ResultatCulture> culturesAConfirmer;

    public ResultatClassement(
            List<ResultatCulture> classementComplet,
            List<ResultatCulture> recommandations,
            List<ResultatCulture> culturesNonEvaluees) {

        this(
                classementComplet,
                recommandations,
                culturesNonEvaluees,
                new ArrayList<>()
        );
    }

    public ResultatClassement(
            List<ResultatCulture> classementComplet,
            List<ResultatCulture> recommandations,
            List<ResultatCulture> culturesNonEvaluees,
            List<ResultatCulture> culturesAConfirmer) {

        this.classementComplet = classementComplet;
        this.recommandations = recommandations;
        this.culturesNonEvaluees = culturesNonEvaluees;
        this.culturesAConfirmer = culturesAConfirmer;
    }

    public List<ResultatCulture> getClassementComplet() {
        return classementComplet;
    }

    public List<ResultatCulture> getRecommandations() {
        return recommandations;
    }

    public List<ResultatCulture> getCulturesNonEvaluees() {
        return culturesNonEvaluees;
    }

    public List<ResultatCulture> getCulturesAConfirmer() {
        return culturesAConfirmer;
    }
}