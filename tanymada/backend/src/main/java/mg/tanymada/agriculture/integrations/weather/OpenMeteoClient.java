
package mg.tanymada.agriculture.integrations.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OpenMeteoClient {

    private static final String API_URL =
            "https://archive-api.open-meteo.com/v1/archive";

    private static final String TEMPERATURE =
            "temperature_2m_mean";

    private static final String PRECIPITATION =
            "precipitation_sum";

    private static final String EVAPOTRANSPIRATION =
            "et0_fao_evapotranspiration";

    private static final String HUMIDITE_SOL =
            "soil_moisture_0_to_7cm_mean";

    private static final String VARIABLES_JOURNALIERES =
            TEMPERATURE + ","
            + PRECIPITATION + ","
            + EVAPOTRANSPIRATION + ","
            + HUMIDITE_SOL;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenMeteoClient() {

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        this.objectMapper = new ObjectMapper();
    }

    /**
     * Récupère les données météorologiques historiques
     * d'un terrain à partir de ses coordonnées.
     */
    public OpenMeteoWeatherData recupererDonnees(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin)
            throws IOException, InterruptedException {

        validerParametres(
                latitude,
                longitude,
                dateDebut,
                dateFin
        );

        URI uri = construireURI(
                latitude,
                longitude,
                dateDebut,
                dateFin
        );

        HttpRequest requete = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(45))
                .header("Accept", "application/json")
                .header("User-Agent", "TanyMada-Agriculture/1.0")
                .GET()
                .build();

        HttpResponse<String> reponse =
                httpClient.send(
                        requete,
                        HttpResponse.BodyHandlers.ofString(
                                StandardCharsets.UTF_8
                        )
                );

        if (reponse.statusCode() != 200) {

            throw new IOException(
                    "Erreur Open-Meteo. HTTP "
                    + reponse.statusCode()
                    + " : "
                    + extraireErreur(reponse.body())
            );
        }

        return analyserReponse(
                reponse.body(),
                latitude,
                longitude,
                dateDebut,
                dateFin
        );
    }

    private URI construireURI(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin) {

        StringBuilder url = new StringBuilder(API_URL);

        url.append("?latitude=").append(latitude);
        url.append("&longitude=").append(longitude);

        url.append("&start_date=").append(dateDebut);
        url.append("&end_date=").append(dateFin);

        url.append("&daily=").append(
                encoder(VARIABLES_JOURNALIERES)
        );

        url.append("&temperature_unit=celsius");
        url.append("&precipitation_unit=mm");

        url.append("&timezone=auto");
        url.append("&timeformat=iso8601");

        url.append("&cell_selection=land");

        return URI.create(url.toString());
    }

    private void validerParametres(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (!Double.isFinite(latitude)
                || latitude < -90
                || latitude > 90) {

            throw new IllegalArgumentException(
                    "Latitude invalide."
            );
        }

        if (!Double.isFinite(longitude)
                || longitude < -180
                || longitude > 180) {

            throw new IllegalArgumentException(
                    "Longitude invalide."
            );
        }

        if (dateDebut == null || dateFin == null) {

            throw new IllegalArgumentException(
                    "Les dates sont obligatoires."
            );
        }

        if (dateDebut.isAfter(dateFin)) {

            throw new IllegalArgumentException(
                    "La date de début doit précéder la date de fin."
            );
        }

        if (dateDebut.isBefore(LocalDate.of(1940, 1, 1))) {

            throw new IllegalArgumentException(
                    "Open-Meteo Archive ne permet pas "
                    + "de demander une période antérieure à 1940."
            );
        }

        if (dateFin.isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être dans le futur."
            );
        }
    }

    private OpenMeteoWeatherData analyserReponse(
            String json,
            double latitudeDemandee,
            double longitudeDemandee,
            LocalDate dateDebut,
            LocalDate dateFin) throws IOException {

        JsonNode racine = objectMapper.readTree(json);

        if (racine == null || racine.isNull()) {

            throw new IOException(
                    "Réponse JSON vide."
            );
        }

        if (racine.path("error").asBoolean(false)) {

            throw new IOException(
                    "Open-Meteo : "
                    + racine.path("reason").asText(
                            "Erreur inconnue."
                    )
            );
        }

        JsonNode daily = racine.path("daily");

        if (!daily.isObject()) {

            throw new IOException(
                    "La réponse ne contient pas "
                    + "les données journalières."
            );
        }

        JsonNode dates = daily.path("time");

        if (!dates.isArray() || dates.isEmpty()) {

            throw new IOException(
                    "Aucune donnée journalière disponible."
            );
        }

        /*
         * Variables indispensables.
         */
        JsonNode temperatures = daily.path(TEMPERATURE);
        JsonNode precipitations = daily.path(PRECIPITATION);

        verifierTableauObligatoire(
                dates,
                temperatures,
                TEMPERATURE
        );

        verifierTableauObligatoire(
                dates,
                precipitations,
                PRECIPITATION
        );

        /*
         * Variables complémentaires facultatives.
         */
        JsonNode evapotranspirations =
                daily.path(EVAPOTRANSPIRATION);

        JsonNode humidites =
                daily.path(HUMIDITE_SOL);

        verifierTableauFacultatif(
                dates,
                evapotranspirations,
                EVAPOTRANSPIRATION
        );

        verifierTableauFacultatif(
                dates,
                humidites,
                HUMIDITE_SOL
        );

        OpenMeteoWeatherData resultat =
                new OpenMeteoWeatherData();

        resultat.setLatitudeDemandee(latitudeDemandee);
        resultat.setLongitudeDemandee(longitudeDemandee);

        double latitudeRecue =
                lireNombreObligatoire(racine, "latitude");

        double longitudeRecue =
                lireNombreObligatoire(racine, "longitude");

        resultat.setLatitude(latitudeRecue);
        resultat.setLongitude(longitudeRecue);

        resultat.setAltitude(
                lireValeur(racine.path("elevation"))
        );

        resultat.setTimezone(
                racine.path("timezone").asText(null)
        );

        resultat.setTimezoneAbbreviation(
                racine.path("timezone_abbreviation").asText(null)
        );

        if (racine.path("utc_offset_seconds").isIntegralNumber()) {

            resultat.setUtcOffsetSeconds(
                    racine.path("utc_offset_seconds").asInt()
            );
        }

        resultat.setDateDebut(dateDebut);
        resultat.setDateFin(dateFin);

        resultat.setEndpoint(API_URL);

        resultat.setUniteTemperature(
                dailyUnite(racine, TEMPERATURE)
        );

        resultat.setUnitePrecipitation(
                dailyUnite(racine, PRECIPITATION)
        );

        resultat.setUniteEvapotranspiration(
                dailyUnite(racine, EVAPOTRANSPIRATION)
        );

        resultat.setUniteHumiditeSol(
                dailyUnite(racine, HUMIDITE_SOL)
        );

        /*
         * Vérification des unités indispensables.
         */
        verifierUnite(
                resultat.getUniteTemperature(),
                "°C",
                TEMPERATURE
        );

        verifierUnite(
                resultat.getUnitePrecipitation(),
                "mm",
                PRECIPITATION
        );

        List<DailyWeatherRecord> donnees =
                new ArrayList<>();

        for (int i = 0; i < dates.size(); i++) {

            LocalDate date;

            try {

                date = LocalDate.parse(
                        dates.get(i).asText()
                );

            } catch (Exception e) {

                throw new IOException(
                        "Date invalide dans la réponse : "
                        + dates.get(i).asText(),
                        e
                );
            }

            DailyWeatherRecord jour =
                    new DailyWeatherRecord();

            jour.setDate(date);

            jour.setTemperatureMoyenne(
                    lireValeur(temperatures.get(i))
            );

            jour.setPrecipitation(
                    lireValeur(precipitations.get(i))
            );

            jour.setEvapotranspiration(
                    lireValeurDisponible(evapotranspirations, i)
            );

            jour.setHumiditeSol(
                    lireValeurDisponible(humidites, i)
            );

            donnees.add(jour);
        }

        resultat.setDonneesJournalieres(donnees);

        return resultat;
    }

    /**
     * Vérifie un tableau obligatoire.
     */
    private void verifierTableauObligatoire(
            JsonNode dates,
            JsonNode valeurs,
            String variable) throws IOException {

        if (!valeurs.isArray()) {

            throw new IOException(
                    "La variable obligatoire "
                    + variable
                    + " est absente ou invalide."
            );
        }

        if (valeurs.size() != dates.size()) {

            throw new IOException(
                    "Longueur incorrecte pour "
                    + variable
            );
        }
    }

    /**
     * Vérifie un tableau facultatif.
     *
     * Une variable absente ou entièrement indisponible
     * ne doit pas bloquer la récupération principale.
     */
    private void verifierTableauFacultatif(
            JsonNode dates,
            JsonNode valeurs,
            String variable) throws IOException {

        if (valeurs.isMissingNode() || valeurs.isNull()) {
            return;
        }

        if (!valeurs.isArray()) {

            throw new IOException(
                    "La variable facultative "
                    + variable
                    + " possède un format invalide."
            );
        }

        if (valeurs.size() != dates.size()) {

            throw new IOException(
                    "Longueur incorrecte pour "
                    + variable
            );
        }
    }

    /**
     * Lit une valeur facultative à un index.
     */
    private Double lireValeurDisponible(
            JsonNode tableau,
            int index) {

        if (tableau == null
                || !tableau.isArray()
                || index >= tableau.size()) {

            return null;
        }

        return lireValeur(tableau.get(index));
    }

    /**
     * Lit une valeur numérique en conservant les null.
     */
    private Double lireValeur(JsonNode noeud) {

        if (noeud == null
                || noeud.isNull()
                || !noeud.isNumber()) {

            return null;
        }

        double valeur = noeud.asDouble();

        if (!Double.isFinite(valeur)) {
            return null;
        }

        return valeur;
    }

    /**
     * Lit un nombre indispensable dans la réponse.
     */
    private double lireNombreObligatoire(
            JsonNode racine,
            String champ) throws IOException {

        JsonNode noeud = racine.path(champ);

        if (!noeud.isNumber()
                || !Double.isFinite(noeud.asDouble())) {

            throw new IOException(
                    "Champ numérique absent ou invalide : "
                    + champ
            );
        }

        return noeud.asDouble();
    }

    private String dailyUnite(
            JsonNode racine,
            String variable) {

        return racine.path("daily_units")
                .path(variable)
                .asText(null);
    }

    private void verifierUnite(
            String unite,
            String uniteAttendue,
            String variable) throws IOException {

        if (unite == null || !unite.equals(uniteAttendue)) {

            throw new IOException(
                    "Unité inattendue pour "
                    + variable
                    + ". Attendue : "
                    + uniteAttendue
                    + ", reçue : "
                    + unite
            );
        }
    }

    private String extraireErreur(String corps) {

        try {

            JsonNode erreur = objectMapper.readTree(corps);

            return erreur.path("reason").asText(corps);

        } catch (Exception e) {

            return corps;
        }
    }

    private String encoder(String valeur) {

        return URLEncoder.encode(
                valeur,
                StandardCharsets.UTF_8
        );
    }
}
