
package mg.tanymada.agriculture.collector.automatic;

import java.io.IOException;
import java.time.LocalDate;

import mg.tanymada.agriculture.engine.profile.ProfilEnvironnemental;

public class AnalyseLocalisationService {

    private final CollecteurAutomatique collecteurAutomatique;

    public AnalyseLocalisationService(
            CollecteurAutomatique collecteurAutomatique) {

        this.collecteurAutomatique = collecteurAutomatique;
    }

    public ProfilEnvironnemental analyser(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin)
            throws IOException, InterruptedException {

        return collecteurAutomatique.collecter(
            latitude,
            longitude,
            dateDebut,
            dateFin
        );
    }
}
