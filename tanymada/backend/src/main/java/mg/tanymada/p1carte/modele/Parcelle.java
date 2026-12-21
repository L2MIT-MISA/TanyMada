package mg.tanymada.p1carte.modele;

/**
 * PERSONNE 1 — une parcelle de terrain (table « parcelle »).
 * Les noms des attributs sont les MÊMES que dans frontend/src/common/types.ts
 * (le front les reçoit tels quels en JSON).
 */
public class Parcelle {

    private String id;
    private String commune;
    private double surfaceHa;
    private String statut;
    private String source;
    private String dateSource;
    private String fiabilite;
    private boolean approximatif;
    private String ownerId;
    private String geometrieGeojson;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCommune() { return commune; }
    public void setCommune(String commune) { this.commune = commune; }
    public double getSurfaceHa() { return surfaceHa; }
    public void setSurfaceHa(double surfaceHa) { this.surfaceHa = surfaceHa; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDateSource() { return dateSource; }
    public void setDateSource(String dateSource) { this.dateSource = dateSource; }
    public String getFiabilite() { return fiabilite; }
    public void setFiabilite(String fiabilite) { this.fiabilite = fiabilite; }
    public boolean isApproximatif() { return approximatif; }
    public void setApproximatif(boolean approximatif) { this.approximatif = approximatif; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public String getGeometrieGeojson() { return geometrieGeojson; }
    public void setGeometrieGeojson(String geometrieGeojson) { this.geometrieGeojson = geometrieGeojson; }
}
