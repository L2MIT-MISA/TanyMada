
package mg.tanymada.agriculture.integrations.weather;

import java.time.LocalDate;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WeatherIndicators {

    private Double temperatureMoyennePeriode;
    private Double precipitationCumulee;
    private Double evapotranspirationCumulee;
    private Double humiditeMoyenneSol;

    private int nombreJours;
    private int joursAvecTemperature;
    private int joursAvecPrecipitation;
    private int joursAvecEvapotranspiration;
    private int joursAvecHumiditeSol;

    private WeatherIndicators() {
    }

    /**
     * Calcule les indicateurs disponibles sur la période reçue.
     *
     * Les valeurs nulles sont ignorées.
     * Les valeurs numériques invalides sont rejetées.
     */
    public static WeatherIndicators calculer(
            OpenMeteoWeatherData donnees) {

        if (donnees == null
                || donnees.getDonneesJournalieres() == null) {

            throw new IllegalArgumentException(
                    "Les données météorologiques sont obligatoires."
            );
        }

        WeatherIndicators resultat = new WeatherIndicators();

        List<DailyWeatherRecord> jours =
                donnees.getDonneesJournalieres();

        double sommeTemperature = 0.0;
        double sommePrecipitation = 0.0;
        double sommeEvapotranspiration = 0.0;
        double sommeHumidite = 0.0;

        for (DailyWeatherRecord jour : jours) {

            if (jour == null) {
                continue;
            }

            resultat.nombreJours++;

            Double temperature = jour.getTemperatureMoyenne();
            Double precipitation = jour.getPrecipitation();
            Double evapotranspiration = jour.getEvapotranspiration();
            Double humidite = jour.getHumiditeSol();

            if (temperature != null) {
                validerValeurFinie(
                        temperature,
                        "Température"
                );

                sommeTemperature += temperature;
                resultat.joursAvecTemperature++;
            }

            if (precipitation != null) {
                validerValeurNonNegative(
                        precipitation,
                        "Précipitations"
                );

                sommePrecipitation += precipitation;
                resultat.joursAvecPrecipitation++;
            }

            if (evapotranspiration != null) {
                validerValeurNonNegative(
                        evapotranspiration,
                        "Évapotranspiration"
                );

                sommeEvapotranspiration += evapotranspiration;
                resultat.joursAvecEvapotranspiration++;
            }

            if (humidite != null) {

                validerValeurNonNegative(
                        humidite,
                        "Humidité du sol"
                );

                if (humidite > 1.0) {
                    throw new IllegalArgumentException(
                            "Humidité volumétrique invalide : " + humidite
                    );
                }

                sommeHumidite += humidite;
                resultat.joursAvecHumiditeSol++;
            }
        }

        if (resultat.joursAvecTemperature > 0) {
            resultat.temperatureMoyennePeriode =
                    sommeTemperature / resultat.joursAvecTemperature;
        }

        if (resultat.joursAvecPrecipitation > 0) {
            resultat.precipitationCumulee = sommePrecipitation;
        }

        if (resultat.joursAvecEvapotranspiration > 0) {
            resultat.evapotranspirationCumulee =
                    sommeEvapotranspiration;
        }

        if (resultat.joursAvecHumiditeSol > 0) {
            resultat.humiditeMoyenneSol =
                    sommeHumidite / resultat.joursAvecHumiditeSol;
        }

        return resultat;
    }

    /**
     * Convertit les indicateurs en mesures compatibles
     * avec le moteur agricole.
     *
     * Les deux indicateurs climatiques principaux exigent
     * une année civile complète et des données quotidiennes
     * complètes : température et précipitations.
     *
     * L'ET0 et l'humidité du sol sont ajoutées seulement
     * si elles sont disponibles pour toutes les journées.
     */
    public Map<String, Double> versMesuresMoteur(
            OpenMeteoWeatherData donnees) {

        if (donnees == null) {
            throw new IllegalArgumentException(
                    "Les données météorologiques sont obligatoires."
            );
        }

        LocalDate debut = donnees.getDateDebut();
        LocalDate fin = donnees.getDateFin();

        if (debut == null || fin == null) {
            throw new IllegalArgumentException(
                    "Les dates de la période sont obligatoires."
            );
        }

        if (debut.getYear() != fin.getYear()
                || !debut.equals(
                        LocalDate.of(debut.getYear(), 1, 1))
                || !fin.equals(
                        LocalDate.of(fin.getYear(), 12, 31))) {

            throw new IllegalStateException(
                    "Une année civile complète est nécessaire "
                    + "pour produire les indicateurs annuels."
            );
        }

        int nombreJoursAttendu =
                Year.of(debut.getYear()).length();

        List<DailyWeatherRecord> jours =
                donnees.getDonneesJournalieres();

        if (jours == null
                || jours.size() != nombreJoursAttendu) {

            throw new IllegalStateException(
                    "Le nombre de journées reçues est incorrect."
            );
        }

        /*
         * Vérification de la continuité chronologique.
         * Cela détecte les doublons, les dates manquantes
         * et les journées désordonnées.
         */
        for (int i = 0; i < jours.size(); i++) {

            DailyWeatherRecord jour = jours.get(i);

            if (jour == null) {
                throw new IllegalStateException(
                        "Une journée est absente à l'index " + i
                );
            }

            LocalDate dateAttendue = debut.plusDays(i);

            if (!dateAttendue.equals(jour.getDate())) {
                throw new IllegalStateException(
                        "Séquence de dates incorrecte. Date attendue : "
                        + dateAttendue
                        + ", date reçue : "
                        + jour.getDate()
                );
            }

            if (jour.getTemperatureMoyenne() == null
                    || jour.getPrecipitation() == null) {

                throw new IllegalStateException(
                        "Température ou précipitations absentes "
                        + "pour le " + jour.getDate()
                );
            }
        }

        /*
         * Tous les contrôles précédents étant effectués,
         * on centralise les calculs dans calculer().
         */
        WeatherIndicators indicateurs = calculer(donnees);

        if (indicateurs.joursAvecTemperature
                != nombreJoursAttendu
                || indicateurs.joursAvecPrecipitation
                != nombreJoursAttendu) {

            throw new IllegalStateException(
                    "Les données climatiques annuelles sont incomplètes."
            );
        }

        Map<String, Double> mesures = new LinkedHashMap<>();

        mesures.put(
                "temperature_moyenne",
                indicateurs.temperatureMoyennePeriode
        );

        mesures.put(
                "pluviometrie_annuelle",
                indicateurs.precipitationCumulee
        );

        /*
         * Les indicateurs complémentaires ne sont intégrés
         * que lorsque leur couverture est complète.
         */
        if (indicateurs.joursAvecEvapotranspiration
                == nombreJoursAttendu) {

            mesures.put(
                    "evapotranspiration_reference",
                    indicateurs.evapotranspirationCumulee
            );
        }

        if (indicateurs.joursAvecHumiditeSol
                == nombreJoursAttendu) {

            mesures.put(
                    "humidite_sol_moyenne",
                    indicateurs.humiditeMoyenneSol
            );
        }

        return mesures;
    }

    private static void validerValeurFinie(
            Double valeur,
            String nomVariable) {

        if (!Double.isFinite(valeur)) {
            throw new IllegalArgumentException(
                    nomVariable + " contient une valeur non finie : "
                    + valeur
            );
        }
    }

    private static void validerValeurNonNegative(
            Double valeur,
            String nomVariable) {

        validerValeurFinie(valeur, nomVariable);

        if (valeur < 0) {
            throw new IllegalArgumentException(
                    nomVariable + " ne peut pas être négative : "
                    + valeur
            );
        }
    }

    public Double getTemperatureMoyennePeriode() {
        return temperatureMoyennePeriode;
    }

    public Double getPrecipitationCumulee() {
        return precipitationCumulee;
    }

    public Double getEvapotranspirationCumulee() {
        return evapotranspirationCumulee;
    }

    public Double getHumiditeMoyenneSol() {
        return humiditeMoyenneSol;
    }

    public int getNombreJours() {
        return nombreJours;
    }

    public int getJoursAvecTemperature() {
        return joursAvecTemperature;
    }

    public int getJoursAvecPrecipitation() {
        return joursAvecPrecipitation;
    }

    public int getJoursAvecEvapotranspiration() {
        return joursAvecEvapotranspiration;
    }

    public int getJoursAvecHumiditeSol() {
        return joursAvecHumiditeSol;
    }
}
