package mg.tanymada.agriculture.engine.scoring;

import java.util.List;
import java.util.Map;

public class ResultatCriteres {

    private Map<String, Double> scoresCriteres;
    private List<CritereNonEvalue> criteresNonEvalues;

    public ResultatCriteres(
            Map<String, Double> scoresCriteres,
            List<CritereNonEvalue> criteresNonEvalues) {

        this.scoresCriteres = scoresCriteres;
        this.criteresNonEvalues = criteresNonEvalues;
    }

    public Map<String, Double> getScoresCriteres() {
        return scoresCriteres;
    }

    public List<CritereNonEvalue> getCriteresNonEvalues() {
        return criteresNonEvalues;
    }
}