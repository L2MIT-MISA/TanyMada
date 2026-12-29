
package mg.tanymada.agriculture.collector.automatic;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

import mg.tanymada.agriculture.engine.profile.ProfilEnvironnemental;
import mg.tanymada.agriculture.integrations.terrain.CopernicusDemClient;
import mg.tanymada.agriculture.integrations.terrain.TerrainData;
import mg.tanymada.agriculture.integrations.weather.OpenMeteoClient;
import mg.tanymada.agriculture.integrations.weather.OpenMeteoWeatherData;
import mg.tanymada.agriculture.integrations.weather.WeatherIndicators;

public class CollecteurAutomatique {

    private final OpenMeteoClient meteoClient;
    private final CopernicusDemClient terrainClient;

    public CollecteurAutomatique() {
        this.meteoClient = new OpenMeteoClient();
        this.terrainClient = new CopernicusDemClient();
    }

    public CollecteurAutomatique(
            OpenMeteoClient meteoClient,
            CopernicusDemClient terrainClient) {

        if (meteoClient == null || terrainClient == null) {
            throw new IllegalArgumentException(
                "Les clients d'acquisition sont obligatoires."
            );
        }

        this.meteoClient = meteoClient;
        this.terrainClient = terrainClient;
    }

    public ProfilEnvironnemental collecter(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin)
            throws IOException, InterruptedException {

        validerCoordonnees(latitude, longitude);
        validerPeriode(dateDebut, dateFin);

        ProfilEnvironnemental profil =
            new ProfilEnvironnemental(
                latitude,
                longitude,
                dateDebut,
                dateFin
            );

        collecterMeteo(
            profil,
            latitude,
            longitude,
            dateDebut,
            dateFin
        );

        collecterTerrain(
            profil,
            latitude,
            longitude
        );

        return profil;
    }

    private void collecterMeteo(
            ProfilEnvironnemental profil,
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin)
            throws IOException, InterruptedException {

        OpenMeteoWeatherData donnees =
            meteoClient.recupererDonnees(
                latitude,
                longitude,
                dateDebut,
                dateFin
            );

        WeatherIndicators indicateurs =
            WeatherIndicators.calculer(donnees);

        Map<String, Double> mesures =
            indicateurs.versMesuresMoteur(donnees);

        if (mesures != null) {
            for (Map.Entry<String, Double> mesure
                    : mesures.entrySet()) {

                profil.ajouterMesure(
                    mesure.getKey(),
                    mesure.getValue(),
                    "OPEN_METEO"
                );
            }
        }
    }

    private void collecterTerrain(
            ProfilEnvironnemental profil,
            double latitude,
            double longitude)
            throws IOException, InterruptedException {

        TerrainData terrain =
            terrainClient.recupererTerrain(
                latitude,
                longitude
            );

        profil.ajouterMesure(
            "altitude",
            terrain.getAltitudeCentre(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesure(
            "altitude_min",
            terrain.getAltitudeMin(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesure(
            "altitude_max",
            terrain.getAltitudeMax(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesure(
            "altitude_moyenne",
            terrain.getAltitudeMoyenne(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesure(
            "amplitude_relief",
            terrain.getAmplitudeRelief(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesure(
            "pente",
            terrain.getPenteDegres(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesure(
            "pente_pourcentage",
            terrain.getPentePourcentage(),
            "COPERNICUS_DEM_GLO90"
        );
    }

    private void validerCoordonnees(
            double latitude,
            double longitude) {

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
    }

    private void validerPeriode(
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException(
                "Les dates de début et de fin sont obligatoires."
            );
        }

        if (dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException(
                "La date de début doit précéder la date de fin."
            );
        }
    }
}
