package mg.tanymada.p4valorisation.modele;

public class IndiceMinier {

    private String id;
    private String nom;
    private String substance;
    private double longitude;
    private double latitude;
    private String statut;
    private String source;

    public String getId() 
    {
        return id;
    }

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getNom() 
    {
        return nom;
    }

    public void setNom(String nom) 
    {
        this.nom = nom;
    }

    public String getSubstance() 
    {
        return substance;
    }

    public void setSubstance(String substance) 
    {
        this.substance = substance;
    }

    public double getLongitude() 
    {
        return longitude;
    }

    public void setLongitude(double longitude) 
    {
        this.longitude = longitude;
    }

    public double getLatitude() 
    {
        return latitude;
    }

    public void setLatitude(double latitude) 
    {
        this.latitude = latitude;
    }

    public String getStatut() 
    {
        return statut;
    }

    public void setStatut(String statut) 
    {
        this.statut = statut;
    }

    public String getSource() 
    {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}