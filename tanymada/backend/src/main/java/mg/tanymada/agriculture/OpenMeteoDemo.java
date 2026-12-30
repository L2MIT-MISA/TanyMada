
package mg.tanymada.agriculture;

import mg.tanymada.agriculture.integrations.weather.DailyWeatherRecord;
import mg.tanymada.agriculture.integrations.weather.OpenMeteoClient;
import mg.tanymada.agriculture.integrations.weather.OpenMeteoWeatherData;
import mg.tanymada.agriculture.integrations.weather.WeatherIndicators;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

public class OpenMeteoDemo {

    public static void main(String[] args) {

        // Exemple : coordonnées d'Antananarivo
        double latitude = -18.91;
        double longitude = 47.53;

        // On utilise une année historique complète
        LocalDate debut = LocalDate.of(2024, 1, 1);
        LocalDate fin = LocalDate.of(2024, 12, 31);

        OpenMeteoClient client = new OpenMeteoClient();

        try {

            System.out.println(
                    "===================================="
            );

            System.out.println(
                    "     TEST OPEN-METEO - TANYMADA"
            );

            System.out.println(
                    "===================================="
            );

            System.out.println("Latitude : " + latitude);
            System.out.println("Longitude : " + longitude);

            System.out.println(
                    "Période : " + debut + " -> " + fin
            );

            System.out.println("\nRécupération des données...");

            OpenMeteoWeatherData donnees =
                    client.recupererDonnees(
                            latitude,
                            longitude,
                            debut,
                            fin
                    );

            System.out.println(
                    "\n[OK] Réponse reçue."
            );

            System.out.println(
                    "Latitude utilisée : "
                    + donnees.getLatitude()
            );

            System.out.println(
                    "Longitude utilisée : "
                    + donnees.getLongitude()
            );

            System.out.println(
                    "Altitude du point : "
                    + donnees.getAltitude()
            );

            System.out.println(
                    "Fuseau horaire : "
                    + donnees.getTimezone()
            );

            System.out.println(
                    "Nombre de journées : "
                    + donnees.getDonneesJournalieres().size()
            );

            System.out.println("\nUnités reçues :");

            System.out.println(
                    "Température : "
                    + donnees.getUniteTemperature()
            );

            System.out.println(
                    "Précipitations : "
                    + donnees.getUnitePrecipitation()
            );

            System.out.println(
                    "ET0 : "
                    + donnees.getUniteEvapotranspiration()
            );

            System.out.println(
                    "Humidité du sol : "
                    + donnees.getUniteHumiditeSol()
            );

            System.out.println(
                    "\n===== PREMIÈRES JOURNÉES ====="
            );

            int limite = Math.min(
                    5,
                    donnees.getDonneesJournalieres().size()
            );

            for (int i = 0; i < limite; i++) {

                DailyWeatherRecord jour =
                        donnees.getDonneesJournalieres().get(i);

                System.out.println(
                        "\nDate : " + jour.getDate()
                );

                System.out.println(
                        "Température moyenne : "
                        + jour.getTemperatureMoyenne()
                );

                System.out.println(
                        "Précipitations : "
                        + jour.getPrecipitation()
                );

                System.out.println(
                        "Evapotranspiration : "
                        + jour.getEvapotranspiration()
                );

                System.out.println(
                        "Humidité du sol : "
                        + jour.getHumiditeSol()
                );
            }

            System.out.println(
                    "\n===== INDICATEURS AGRÉGÉS ====="
            );

            WeatherIndicators indicateurs =
                    WeatherIndicators.calculer(donnees);

            System.out.println(
                    "Température moyenne : "
                    + indicateurs.getTemperatureMoyennePeriode()
                    + " °C"
            );

            System.out.println(
                    "Précipitations cumulées : "
                    + indicateurs.getPrecipitationCumulee()
                    + " mm"
            );

            System.out.println(
                    "Evapotranspiration cumulée : "
                    + indicateurs.getEvapotranspirationCumulee()
            );

            System.out.println(
                    "Humidité moyenne du sol : "
                    + indicateurs.getHumiditeMoyenneSol()
            );

            System.out.println(
                    "\n===== MESURES POUR LE MOTEUR ====="
            );

            Map<String, Double> mesures =
                    indicateurs.versMesuresMoteur(donnees);

            for (Map.Entry<String, Double> entree
                    : mesures.entrySet()) {

                System.out.println(
                        entree.getKey()
                        + " = "
                        + entree.getValue()
                );
            }

            System.out.println(
                    "\n[SUCCÈS] Intégration Open-Meteo terminée."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println(
                    "[ERREUR] Requête interrompue."
            );

        } catch (IOException e) {

            System.err.println(
                    "[ERREUR API] " + e.getMessage()
            );

        } catch (Exception e) {

            System.err.println(
                    "[ERREUR] " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
