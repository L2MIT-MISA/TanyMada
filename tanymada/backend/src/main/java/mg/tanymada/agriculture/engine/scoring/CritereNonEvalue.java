package mg.tanymada.agriculture.engine.scoring;

public class CritereNonEvalue {

    private String critere;
    private String raison;

    public CritereNonEvalue(String critere, String raison) {
        this.critere = critere;
        this.raison = raison;
    }

    public String getCritere() {
        return critere;
    }

    public String getRaison() {
        return raison;
    }
}