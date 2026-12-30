
package mg.tanymada.agriculture;

import mg.tanymada.agriculture.integrations.weather.DailyWeatherRecord;
import mg.tanymada.agriculture.integrations.weather.OpenMeteoClient;
import mg.tanymada.agriculture.integrations.weather.OpenMeteoWeatherData;
import mg.tanymada.agriculture.integrations.weather.WeatherIndicators;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class OpenMeteoClientTest {

    @Test
    @DisplayName("Récupération des données historiques Open-Meteo")
    void testerRecuperationDonnees() throws Exception {

        double latitude = -18.91;
        double longitude = 47.53;

        LocalDate debut = LocalDate.of(2024, 1, 1);
        LocalDate fin = LocalDate.of(2024, 12, 31);

        OpenMeteoClient client = new OpenMeteoClient();

        OpenMeteoWeatherData donnees =
                client.recupererDonnees(
                        latitude,
                        longitude,
                        debut,
                        fin
                );

        assertNotNull(donnees, "La réponse ne doit pas être null.");

        assertNotNull(
                donnees.getDonneesJournalieres(),
                "La liste journalière doit exister."
        );

        assertFalse(
                donnees.getDonneesJournalieres().isEmpty(),
                "L'API doit retourner des données."
        );

        assertEquals(
                latitude,
                donnees.getLatitude(),
                0.1
        );

        assertEquals(
                longitude,
                donnees.getLongitude(),
                0.1
        );

        assertNotNull(donnees.getTimezone());

        assertEquals(
                366,
                donnees.getDonneesJournalieres().size(),
                "2024 est une année bissextile."
        );




        assertEquals(
                -18.91,
                donnees.getLatitudeDemandee(),
                0.001
        );

        assertEquals(
                47.53,
                donnees.getLongitudeDemandee(),
                0.001
        );

        assertTrue(Double.isFinite(donnees.getLatitude()));
        assertTrue(Double.isFinite(donnees.getLongitude()));

        assertNotNull(donnees.getAltitude());
        assertEquals("m", donnees.getUniteAltitude());

        assertEquals("Open-Meteo", donnees.getFournisseur());
        assertEquals("0-7 cm", donnees.getProfondeurHumiditeSol());

        assertEquals("°C", donnees.getUniteTemperature());
        assertEquals("mm", donnees.getUnitePrecipitation());

        assertEquals(
                LocalDate.of(2024, 1, 1),
                donnees.getDonneesJournalieres().get(0).getDate()
        );

        assertEquals(
                LocalDate.of(2024, 12, 31),
                donnees.getDonneesJournalieres()
                        .get(donnees.getDonneesJournalieres().size() - 1)
                        .getDate()
        );


        for (DailyWeatherRecord jour :
                donnees.getDonneesJournalieres()) {

            assertNotNull(
                    jour.getDate(),
                    "Chaque journée doit posséder une date."
            );
        }

        WeatherIndicators indicateurs =
                WeatherIndicators.calculer(donnees);

        assertNotNull(indicateurs);

        assertNotNull(
                indicateurs.getTemperatureMoyennePeriode()
        );

        assertNotNull(
                indicateurs.getPrecipitationCumulee()
        );

        

        Map<String, Double> mesures =
                indicateurs.versMesuresMoteur(donnees);

        assertNotNull(mesures);
        assertFalse(mesures.isEmpty());

        assertTrue(
                mesures.containsKey("temperature_moyenne"),
                "La température moyenne doit être disponible."
        );

        assertTrue(
                mesures.containsKey("pluviometrie_annuelle"),
                "La pluviométrie doit être disponible."
        );

        for (Map.Entry<String, Double> entree :
                mesures.entrySet()) {

            assertNotNull(entree.getKey());
            assertNotNull(entree.getValue());

            assertTrue(
                    Double.isFinite(entree.getValue()),
                    "Une mesure ne doit pas être NaN ou infinie."
            );
        }



        assertEquals(
                366,
                indicateurs.getNombreJours()
        );

        assertEquals(
                366,
                indicateurs.getJoursAvecTemperature()
        );

        assertEquals(
                366,
                indicateurs.getJoursAvecPrecipitation()
        );

        assertTrue(
                indicateurs.getJoursAvecEvapotranspiration() >= 0
        );

        assertTrue(
                indicateurs.getJoursAvecHumiditeSol() >= 0
        );

        System.out.println(
                "Jours avec ET0 : "
                + indicateurs.getJoursAvecEvapotranspiration()
        );

        System.out.println(
                "Jours avec humidité du sol : "
                + indicateurs.getJoursAvecHumiditeSol()
        );

        System.out.println(
                "ET0 cumulée : "
                + indicateurs.getEvapotranspirationCumulee()
        );

        System.out.println(
                "Humidité moyenne du sol : "
                + indicateurs.getHumiditeMoyenneSol()
        );

        System.out.println(
                "Mesures disponibles pour le moteur : "
                + mesures.size()
        );



        System.out.println("====================================");
        System.out.println(" TEST OPEN-METEO REUSSI");
        System.out.println("====================================");

        System.out.println(
                "Journées récupérées : "
                + donnees.getDonneesJournalieres().size()
        );

        System.out.println(
                "Température moyenne : "
                + indicateurs.getTemperatureMoyennePeriode()
        );

        System.out.println(
                "Précipitations cumulées : "
                + indicateurs.getPrecipitationCumulee()
        );

        System.out.println("Mesures pour le moteur :");

        for (Map.Entry<String, Double> entree :
                mesures.entrySet()) {

            System.out.println(
                    entree.getKey() + " = " + entree.getValue()
            );
        }


        System.out.println("Coordonnées demandées : "
                + donnees.getLatitudeDemandee()
                + ", " + donnees.getLongitudeDemandee());

        System.out.println("Cellule météo utilisée : "
                + donnees.getLatitude()
                + ", " + donnees.getLongitude());

        System.out.println("Altitude : "
                + donnees.getAltitude()
                + " " + donnees.getUniteAltitude());

        System.out.println("Profondeur humidité du sol : "
                + donnees.getProfondeurHumiditeSol());

        System.out.println("Fournisseur : "
                + donnees.getFournisseur());



    }
}
