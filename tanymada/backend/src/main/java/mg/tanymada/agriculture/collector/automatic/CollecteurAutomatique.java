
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
        this(new OpenMeteoClient(), new CopernicusDemClient());
    }

    public CollecteurAutomatique(
            OpenMeteoClient meteoClient,
            CopernicusDemClient terrainClient) {

        this.meteoClient = meteoClient;
        this.terrainClient = terrainClient;
    }

    public ProfilEnvironnemental collecter(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin)
            throws IOException, InterruptedException {

        ProfilEnvironnemental profil =
            new ProfilEnvironnemental(
                latitude,
                longitude,
                dateDebut,
                dateFin
            );

        // Acquisition météorologique.
        OpenMeteoWeatherData donneesMeteo =
            meteoClient.recupererDonnees(
                latitude,
                longitude,
                dateDebut,
                dateFin
            );

        WeatherIndicators indicateurs =
            WeatherIndicators.calculer(donneesMeteo);

        Map<String, Double> mesuresMeteo =
            indicateurs.versMesuresMoteur(donneesMeteo);

        if (mesuresMeteo != null) {
            for (Map.Entry<String, Double> entree
                    : mesuresMeteo.entrySet()) {

                profil.ajouterMesureAutomatique(
                    entree.getKey(),
                    entree.getValue(),
                    "OPEN_METEO"
                );
            }
        }

        // Acquisition topographique.
        TerrainData terrain =
            terrainClient.recupererTerrain(latitude, longitude);

        profil.ajouterMesureAutomatique(
            "altitude",
            terrain.getAltitudeCentre(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesureAutomatique(
            "altitude_min",
            terrain.getAltitudeMin(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesureAutomatique(
            "altitude_max",
            terrain.getAltitudeMax(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesureAutomatique(
            "altitude_moyenne",
            terrain.getAltitudeMoyenne(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesureAutomatique(
            "amplitude_relief",
            terrain.getAmplitudeRelief(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesureAutomatique(
            "pente",
            terrain.getPenteDegres(),
            "COPERNICUS_DEM_GLO90"
        );

        profil.ajouterMesureAutomatique(
            "pente_pourcentage",
            terrain.getPentePourcentage(),
            "COPERNICUS_DEM_GLO90"
        );

        return profil;
    }
}
