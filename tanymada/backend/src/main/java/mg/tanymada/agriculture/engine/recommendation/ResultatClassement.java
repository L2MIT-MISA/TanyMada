package mg.tanymada.agriculture.engine.recommendation;

import java.util.List;

public class ResultatClassement {

    private List<ResultatCulture> classementComplet;
    private List<ResultatCulture> recommandations;
    private List<ResultatCulture> culturesNonEvaluees;

    public ResultatClassement(
            List<ResultatCulture> classementComplet,
            List<ResultatCulture> recommandations,
            List<ResultatCulture> culturesNonEvaluees) {

        this.classementComplet = classementComplet;
        this.recommandations = recommandations;
        this.culturesNonEvaluees = culturesNonEvaluees;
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
}