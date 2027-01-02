
package mg.tanymada.agriculture.collector.manual;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

import mg.tanymada.agriculture.collector.automatic.CollecteurAutomatique;
import mg.tanymada.agriculture.engine.profile.ProfilEnvironnemental;

public class AnalysePersonnelleService {

    private final CollecteurAutomatique collecteurAutomatique;
    private final CollecteurManuel collecteurManuel;

    public AnalysePersonnelleService(
            CollecteurAutomatique collecteurAutomatique,
            CollecteurManuel collecteurManuel) {

        this.collecteurAutomatique = collecteurAutomatique;
        this.collecteurManuel = collecteurManuel;
    }

    public ProfilEnvironnemental analyser(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin,
            Map<String, Double> mesuresPersonnelles)
            throws IOException, InterruptedException {

        // 1. Récupérer les données automatiques.
        ProfilEnvironnemental profil =
            collecteurAutomatique.collecter(
                latitude,
                longitude,
                dateDebut,
                dateFin
            );

        // 2. Appliquer les mesures personnelles.
        // Elles deviennent prioritaires pour les mêmes indicateurs.
        collecteurManuel.completer(
            profil,
            mesuresPersonnelles
        );

        return profil;
    }
}
