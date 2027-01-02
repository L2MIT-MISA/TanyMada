package mg.tanymada.agriculture.integrations.terrain;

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
import java.util.Locale;

public class CopernicusDemClient {

    private static final String API_URL =
            "https://api.open-meteo.com/v1/elevation";

    private static final double RESOLUTION_METRES = 90.0;

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public CopernicusDemClient() {

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        this.objectMapper = new ObjectMapper();
    }

    /**
     * Analyse le terrain autour d'un point central.
     *
     * Le pas par défaut est de 90 mètres.
     * La grille couvre environ 180 m x 180 m.
     */
    public TerrainData recupererTerrain(
            double latitude,
            double longitude)
            throws IOException, InterruptedException {

        return recupererTerrain(latitude, longitude, 90.0);
    }

    /**
     * Permet de choisir le pas entre les points de la grille.
     */
    public TerrainData recupererTerrain(
            double latitude,
            double longitude,
            double pasMetres)
            throws IOException, InterruptedException {

        validerParametres(latitude, longitude, pasMetres);

        double[][] coordonnees =
                construireGrille(latitude, longitude, pasMetres);

        URI uri = construireURI(coordonnees);

        HttpRequest requete = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .header("User-Agent", "TanyMada-Agriculture/1.0")
                .GET()
                .build();

        HttpResponse<String> reponse = httpClient.send(
                requete,
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                )
        );

        if (reponse.statusCode() != 200) {
            throw new IOException(
                    "Erreur Copernicus DEM via Open-Meteo. HTTP "
                    + reponse.statusCode()
                    + " : "
                    + reponse.body()
            );
        }

        return analyserReponse(
                reponse.body(),
                latitude,
                longitude,
                pasMetres
        );
    }

    private void validerParametres(
            double latitude,
            double longitude,
            double pasMetres) {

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

        if (!Double.isFinite(pasMetres)
                || pasMetres < 30
                || pasMetres > 500) {

            throw new IllegalArgumentException(
                    "Le pas d'échantillonnage doit être compris "
                    + "entre 30 et 500 mètres."
            );
        }

        if (Math.abs(latitude) >= 89.0) {
            throw new IllegalArgumentException(
                    "Latitude trop proche des pôles pour "
                    + "cette grille d'échantillonnage."
            );
        }
    }

    /**
     * Construit une grille de 3 lignes et 3 colonnes.
     *
     * L'ordre est :
     *
     * 0 1 2 : nord
     * 3 4 5 : centre
     * 6 7 8 : sud
     */
    private double[][] construireGrille(
            double latitude,
            double longitude,
            double pasMetres) {

        double deltaLatitude = pasMetres / 111320.0;

        double cosLatitude = Math.cos(
                Math.toRadians(latitude)
        );

        double deltaLongitude =
                pasMetres / (111320.0 * cosLatitude);

        double[][] coordonnees = new double[9][2];

        int index = 0;

        for (int ligne = 0; ligne < 3; ligne++) {

            for (int colonne = 0; colonne < 3; colonne++) {

                double decalageNord = 1 - ligne;
                double decalageEst = colonne - 1;

                double lat = latitude
                        + decalageNord * deltaLatitude;

                double lon = longitude
                        + decalageEst * deltaLongitude;

                coordonnees[index][0] = lat;
                coordonnees[index][1] = lon;

                index++;
            }
        }

        return coordonnees;
    }

    private URI construireURI(double[][] coordonnees) {

        StringBuilder latitudes = new StringBuilder();
        StringBuilder longitudes = new StringBuilder();

        for (int i = 0; i < coordonnees.length; i++) {

            if (i > 0) {
                latitudes.append(",");
                longitudes.append(",");
            }

            latitudes.append(
                    String.format(
                            Locale.US,
                            "%.7f",
                            coordonnees[i][0]
                    )
            );

            longitudes.append(
                    String.format(
                            Locale.US,
                            "%.7f",
                            coordonnees[i][1]
                    )
            );
        }

        String url = API_URL
                + "?latitude="
                + encoder(latitudes.toString())
                + "&longitude="
                + encoder(longitudes.toString());

        return URI.create(url);
    }

    private TerrainData analyserReponse(
            String corps,
            double latitude,
            double longitude,
            double pasMetres)
            throws IOException {

        JsonNode racine = objectMapper.readTree(corps);

        if (racine.path("error").asBoolean(false)) {
            throw new IOException(
                    "Erreur de l'API Elevation : "
                    + racine.path("reason").asText(
                            "Erreur inconnue"
                    )
            );
        }

        JsonNode elevations = racine.get("elevation");

        if (elevations == null
                || !elevations.isArray()
                || elevations.size() != 9) {

            throw new IOException(
                    "Réponse DEM invalide : "
                    + "9 valeurs d'altitude étaient attendues."
            );
        }

        double[] valeurs = new double[9];

        double minimum = Double.POSITIVE_INFINITY;
        double maximum = Double.NEGATIVE_INFINITY;
        double somme = 0.0;

        for (int i = 0; i < 9; i++) {

            JsonNode valeur = elevations.get(i);

            if (valeur == null
                    || !valeur.isNumber()
                    || !Double.isFinite(valeur.asDouble())) {

                throw new IOException(
                        "Altitude invalide à la position " + i
                );
            }

            valeurs[i] = valeur.asDouble();

            minimum = Math.min(minimum, valeurs[i]);
            maximum = Math.max(maximum, valeurs[i]);

            somme += valeurs[i];
        }

        double moyenne = somme / 9.0;

        double amplitude = maximum - minimum;

        double[] pente = calculerPente(
                valeurs,
                pasMetres
        );

        return new TerrainData(
                latitude,
                longitude,
                valeurs[4],
                minimum,
                maximum,
                moyenne,
                amplitude,
                pente[0],
                pente[1],
                RESOLUTION_METRES,
                pasMetres,
                "Open-Meteo Elevation API",
                "Copernicus DEM GLO-90"
        );
    }

    /**
     * Calcul de pente selon une approximation de Horn
     * appliquée à une grille 3 x 3.
     *
     * Résultat :
     * pente[0] = degrés
     * pente[1] = pourcentage
     */
    private double[] calculerPente(
            double[] z,
            double pasMetres) {

        double dzdx = (
                (z[2] + 2 * z[5] + z[8])
                - (z[0] + 2 * z[3] + z[6])
        ) / (8.0 * pasMetres);

        double dzdy = (
                (z[6] + 2 * z[7] + z[8])
                - (z[0] + 2 * z[1] + z[2])
        ) / (8.0 * pasMetres);

        double gradient = Math.sqrt(
                dzdx * dzdx + dzdy * dzdy
        );

        double degres = Math.toDegrees(
                Math.atan(gradient)
        );

        double pourcentage = gradient * 100.0;

        return new double[]{
                degres,
                pourcentage
        };
    }

    private String encoder(String valeur) {

        return URLEncoder.encode(
                valeur,
                StandardCharsets.UTF_8
        );
    }
}