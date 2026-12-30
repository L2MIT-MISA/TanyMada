package mg.tanymada.agriculture.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import mg.tanymada.agriculture.engine.recommendation.ResultatClassement;

public class AnalyseResponse {

    private String statut;
    private String mode;

    private double latitude;
    private double longitude;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private LocalDateTime dateAnalyse;

    private Map<String, Double> mesures;
    private Map<String, String> sources;

    private List<String> criteresManquants;

    private ResultatClassement classement;

    public AnalyseResponse() {
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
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

    public LocalDateTime getDateAnalyse() {
        return dateAnalyse;
    }

    public void setDateAnalyse(LocalDateTime dateAnalyse) {
        this.dateAnalyse = dateAnalyse;
    }

    public Map<String, Double> getMesures() {
        return mesures;
    }

    public void setMesures(Map<String, Double> mesures) {
        this.mesures = mesures;
    }

    public Map<String, String> getSources() {
        return sources;
    }

    public void setSources(Map<String, String> sources) {
        this.sources = sources;
    }

    public List<String> getCriteresManquants() {
        return criteresManquants;
    }

    public void setCriteresManquants(List<String> criteresManquants) {
        this.criteresManquants = criteresManquants;
    }

    public ResultatClassement getClassement() {
        return classement;
    }

    public void setClassement(ResultatClassement classement) {
        this.classement = classement;
    }
}