package mg.tanymada.agriculture.integrations.terrain;

public class TerrainData {

    private double latitude;
    private double longitude;

    private double altitudeCentre;
    private double altitudeMin;
    private double altitudeMax;
    private double altitudeMoyenne;

    private double amplitudeRelief;
    private double penteDegres;
    private double pentePourcentage;

    private double resolutionMetres;
    private double pasEchantillonnageMetres;

    private String source;
    private String modeleNumerique;

    public TerrainData(
            double latitude,
            double longitude,
            double altitudeCentre,
            double altitudeMin,
            double altitudeMax,
            double altitudeMoyenne,
            double amplitudeRelief,
            double penteDegres,
            double pentePourcentage,
            double resolutionMetres,
            double pasEchantillonnageMetres,
            String source,
            String modeleNumerique) {

        this.latitude = latitude;
        this.longitude = longitude;
        this.altitudeCentre = altitudeCentre;
        this.altitudeMin = altitudeMin;
        this.altitudeMax = altitudeMax;
        this.altitudeMoyenne = altitudeMoyenne;
        this.amplitudeRelief = amplitudeRelief;
        this.penteDegres = penteDegres;
        this.pentePourcentage = pentePourcentage;
        this.resolutionMetres = resolutionMetres;
        this.pasEchantillonnageMetres = pasEchantillonnageMetres;
        this.source = source;
        this.modeleNumerique = modeleNumerique;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getAltitudeCentre() {
        return altitudeCentre;
    }

    public double getAltitudeMin() {
        return altitudeMin;
    }

    public double getAltitudeMax() {
        return altitudeMax;
    }

    public double getAltitudeMoyenne() {
        return altitudeMoyenne;
    }

    public double getAmplitudeRelief() {
        return amplitudeRelief;
    }

    public double getPenteDegres() {
        return penteDegres;
    }

    public double getPentePourcentage() {
        return pentePourcentage;
    }

    public double getResolutionMetres() {
        return resolutionMetres;
    }

    public double getPasEchantillonnageMetres() {
        return pasEchantillonnageMetres;
    }

    public String getSource() {
        return source;
    }

    public String getModeleNumerique() {
        return modeleNumerique;
    }
}