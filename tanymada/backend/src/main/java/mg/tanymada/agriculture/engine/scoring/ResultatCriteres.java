package mg.tanymada.agriculture.engine.scoring;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ResultatCriteres {

    private Map<String, Double> scoresCriteres;
    private List<CritereNonEvalue> criteresNonEvalues;
    private Set<String> criteresAttendus;

    public ResultatCriteres(
            Map<String, Double> scoresCriteres,
            List<CritereNonEvalue> criteresNonEvalues) {

        this(
                scoresCriteres,
                criteresNonEvalues,
                scoresCriteres == null
                        ? new LinkedHashSet<>()
                        : scoresCriteres.keySet()
        );
    }

    public ResultatCriteres(
            Map<String, Double> scoresCriteres,
            List<CritereNonEvalue> criteresNonEvalues,
            Set<String> criteresAttendus) {

        this.scoresCriteres = scoresCriteres == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(scoresCriteres);

        this.criteresNonEvalues = criteresNonEvalues == null
                ? new ArrayList<>()
                : new ArrayList<>(criteresNonEvalues);

        this.criteresAttendus = criteresAttendus == null
                ? new LinkedHashSet<>()
                : new LinkedHashSet<>(criteresAttendus);
    }

    public Map<String, Double> getScoresCriteres() {
        return scoresCriteres;
    }

    public List<CritereNonEvalue> getCriteresNonEvalues() {
        return criteresNonEvalues;
    }

    public Set<String> getCriteresAttendus() {
        return criteresAttendus;
    }

    public int getNombreCriteresAttendus() {
        return criteresAttendus.size();
    }

    public int getNombreCriteresEvalues() {
        return scoresCriteres.size();
    }

    public double getTauxCouverture() {
        if (criteresAttendus.isEmpty()) {
            return 0.0;
        }

        return (double) scoresCriteres.size()
                / criteresAttendus.size();
    }
}