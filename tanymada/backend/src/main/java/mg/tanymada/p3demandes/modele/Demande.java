package mg.tanymada.p3demandes.modele;

/**
 * PERSONNE 3 — une demande foncière (table « demande »).
 * Les noms des attributs sont les MÊMES que dans frontend/src/common/types.ts
 * (le front les reçoit tels quels en JSON).
 */
public class Demande {

    private String id;
    private String type;
    private String demandeurId;
    private String parcelId;
    private String message;
    private String etape;
    private String motif;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDemandeurId() { return demandeurId; }
    public void setDemandeurId(String demandeurId) { this.demandeurId = demandeurId; }
    public String getParcelId() { return parcelId; }
    public void setParcelId(String parcelId) { this.parcelId = parcelId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getEtape() { return etape; }
    public void setEtape(String etape) { this.etape = etape; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
}
