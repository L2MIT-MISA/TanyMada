
package mg.tanymada.agriculture.integrations.weather;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OpenMeteoWeatherData {

    // Coordonnées demandées par notre application
    private double latitudeDemandee;
    private double longitudeDemandee;

    // Coordonnées de la cellule météorologique utilisée
    private double latitude;
    private double longitude;

    // Altitude de la cellule, en mètres
    private Double altitude;
    private String uniteAltitude = "m";

    private String timezone;
    private String timezoneAbbreviation;
    private Integer utcOffsetSeconds;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private String uniteTemperature;
    private String unitePrecipitation;
    private String uniteEvapotranspiration;
    private String uniteHumiditeSol;

    // Profondeur de la variable d'humidité demandée
    private String profondeurHumiditeSol = "0-7 cm";

    // Fournisseur des données
    private String fournisseur = "Open-Meteo";
    private String endpoint;
    private String modeleSource = "best_match";

    private List<DailyWeatherRecord> donneesJournalieres;

    public OpenMeteoWeatherData() {
        this.donneesJournalieres = new ArrayList<>();
    }

    public double getLatitudeDemandee() {
        return latitudeDemandee;
    }

    public void setLatitudeDemandee(double latitudeDemandee) {
        this.latitudeDemandee = latitudeDemandee;
    }

    public double getLongitudeDemandee() {
        return longitudeDemandee;
    }

    public void setLongitudeDemandee(double longitudeDemandee) {
        this.longitudeDemandee = longitudeDemandee;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public Double getAltitude() {
        return altitude;
    }

    public void setAltitude(Double altitude) {
        this.altitude = altitude;
    }

    public String getUniteAltitude() {
        return uniteAltitude;
    }

    public void setUniteAltitude(String uniteAltitude) {
        this.uniteAltitude = uniteAltitude;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getTimezoneAbbreviation() {
        return timezoneAbbreviation;
    }

    public void setTimezoneAbbreviation(String timezoneAbbreviation) {
        this.timezoneAbbreviation = timezoneAbbreviation;
    }

    public Integer getUtcOffsetSeconds() {
        return utcOffsetSeconds;
    }

    public void setUtcOffsetSeconds(Integer utcOffsetSeconds) {
        this.utcOffsetSeconds = utcOffsetSeconds;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getUniteTemperature() {
        return uniteTemperature;
    }

    public void setUniteTemperature(String uniteTemperature) {
        this.uniteTemperature = uniteTemperature;
    }

    public String getUnitePrecipitation() {
        return unitePrecipitation;
    }

    public void setUnitePrecipitation(String unitePrecipitation) {
        this.unitePrecipitation = unitePrecipitation;
    }

    public String getUniteEvapotranspiration() {
        return uniteEvapotranspiration;
    }

    public void setUniteEvapotranspiration(String uniteEvapotranspiration) {
        this.uniteEvapotranspiration = uniteEvapotranspiration;
    }

    public String getUniteHumiditeSol() {
        return uniteHumiditeSol;
    }

    public void setUniteHumiditeSol(String uniteHumiditeSol) {
        this.uniteHumiditeSol = uniteHumiditeSol;
    }

    public String getProfondeurHumiditeSol() {
        return profondeurHumiditeSol;
    }

    public void setProfondeurHumiditeSol(String profondeurHumiditeSol) {
        this.profondeurHumiditeSol = profondeurHumiditeSol;
    }

    public String getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(String fournisseur) {
        this.fournisseur = fournisseur;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getModeleSource() {
        return modeleSource;
    }

    public void setModeleSource(String modeleSource) {
        this.modeleSource = modeleSource;
    }

    public List<DailyWeatherRecord> getDonneesJournalieres() {
        return donneesJournalieres;
    }

    public void setDonneesJournalieres(
            List<DailyWeatherRecord> donneesJournalieres) {

        if (donneesJournalieres == null) {
            this.donneesJournalieres = new ArrayList<>();
        } else {
            this.donneesJournalieres = donneesJournalieres;
        }
    }
}
