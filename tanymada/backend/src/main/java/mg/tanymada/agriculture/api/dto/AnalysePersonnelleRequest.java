package mg.tanymada.agriculture.api.dto;

import java.util.Map;

public class AnalysePersonnelleRequest extends AnalyseRequest {

    private Map<String, Double> mesures;

    public AnalysePersonnelleRequest() {
    }

    public Map<String, Double> getMesures() {
        return mesures;
    }

    public void setMesures(Map<String, Double> mesures) {
        this.mesures = mesures;
    }
}