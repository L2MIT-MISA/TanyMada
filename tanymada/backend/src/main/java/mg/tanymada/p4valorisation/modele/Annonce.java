package mg.tanymada.p4valorisation.modele;

/**
 * PERSONNE 4 — une annonce de vente (table « annonce »).
 * Les noms des attributs sont les MÊMES que dans frontend/src/common/types.ts
 * (le front les reçoit tels quels en JSON).
 */
public class Annonce {

    private String id;
    private String parcelId;
    private long prixAriary;
    private String statut;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getParcelId() { return parcelId; }
    public void setParcelId(String parcelId) { this.parcelId = parcelId; }
    public long getPrixAriary() { return prixAriary; }
    public void setPrixAriary(long prixAriary) { this.prixAriary = prixAriary; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
