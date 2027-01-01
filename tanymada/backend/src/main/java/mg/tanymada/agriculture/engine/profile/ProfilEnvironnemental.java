
package mg.tanymada.agriculture.engine.profile;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class ProfilEnvironnemental {

    private final double latitude;
    private final double longitude;
    private final LocalDate dateDebut;
    private final LocalDate dateFin;

    private final Map<String, Double> mesuresAutomatiques;
    private final Map<String, Double> mesuresManuelles;

    private final Map<String, String> sourcesAutomatiques;

    private String textureSol;
    private String sourceTextureSol;

    public ProfilEnvironnemental(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (!Double.isFinite(latitude)
                || latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude invalide.");
        }

        if (!Double.isFinite(longitude)
                || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude invalide.");
        }

        if (dateDebut == null || dateFin == null
                || dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException("Période invalide.");
        }

        this.latitude = latitude;
        this.longitude = longitude;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;

        this.mesuresAutomatiques = new LinkedHashMap<>();
        this.mesuresManuelles = new LinkedHashMap<>();
        this.sourcesAutomatiques = new LinkedHashMap<>();
    }

    public void ajouterMesureAutomatique(
            String indicateur,
            Double valeur,
            String source) {

        validerIndicateur(indicateur);

        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException(
                "La source automatique est obligatoire."
            );
        }

        if (valeur == null) {
            return;
        }

        if (!Double.isFinite(valeur)) {
            throw new IllegalArgumentException(
                "Valeur automatique invalide : " + indicateur
            );
        }

        mesuresAutomatiques.put(indicateur, valeur);
        sourcesAutomatiques.put(indicateur, source);
    }

    public void ajouterMesureManuelle(
            String indicateur,
            Double valeur) {

        validerIndicateur(indicateur);

        if (valeur == null || !Double.isFinite(valeur)) {
            throw new IllegalArgumentException(
                "Valeur manuelle invalide : " + indicateur
            );
        }

        mesuresManuelles.put(indicateur, valeur);
    }

    /**
     * La mesure manuelle est prioritaire.
     * À défaut, on utilise la mesure automatique.
     */
    public Double getMesure(String indicateur) {

        if (mesuresManuelles.containsKey(indicateur)) {
            return mesuresManuelles.get(indicateur);
        }

        return mesuresAutomatiques.get(indicateur);
    }

    public String getSource(String indicateur) {

        if (mesuresManuelles.containsKey(indicateur)) {
            return "SAISIE_MANUELLE";
        }

        return sourcesAutomatiques.get(indicateur);
    }

    public boolean contientMesure(String indicateur) {
        return getMesure(indicateur) != null;
    }

    /**
     * Mesures finales à transmettre au moteur.
     */
    public Map<String, Double> getMesures() {

        Map<String, Double> resultat =
            new LinkedHashMap<>(mesuresAutomatiques);

        resultat.putAll(mesuresManuelles);

        return Collections.unmodifiableMap(resultat);
    }

    public Map<String, Double> getMesuresAutomatiques() {
        return Collections.unmodifiableMap(mesuresAutomatiques);
    }

    public Map<String, Double> getMesuresManuelles() {
        return Collections.unmodifiableMap(mesuresManuelles);
    }

    public Map<String, String> getSourcesAutomatiques() {
        return Collections.unmodifiableMap(sourcesAutomatiques);
    }

    public Map<String, String> getSources() {

        Map<String, String> resultat =
            new LinkedHashMap<>(sourcesAutomatiques);

        for (String indicateur : mesuresManuelles.keySet()) {
            resultat.put(indicateur, "SAISIE_MANUELLE");
        }

        return Collections.unmodifiableMap(resultat);
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    private void validerIndicateur(String indicateur) {

        if (indicateur == null || indicateur.isBlank()) {
            throw new IllegalArgumentException(
                "Le code de l'indicateur est obligatoire."
            );
        }
    }

    public void ajouterTextureSol(
        String textureSol,
        String source) {

        if (textureSol == null || textureSol.isBlank()) {
            throw new IllegalArgumentException(
                    "La texture du sol est obligatoire."
            );
        }

        String texture = textureSol.trim().toUpperCase();

        if (!Set.of("LEGERE", "MOYENNE", "LOURDE", "ORGANIQUE").contains(texture)) 
        {           
             throw new IllegalArgumentException(
                    "Catégorie de texture invalide."
            );
        }

        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException(
                    "La source de texture est obligatoire."
            );
        }

        this.textureSol = texture;
        this.sourceTextureSol = source;
    }

    public String getTextureSol() {
        return textureSol;
    }

    public String getSourceTextureSol() {
        return sourceTextureSol;
    }
}
