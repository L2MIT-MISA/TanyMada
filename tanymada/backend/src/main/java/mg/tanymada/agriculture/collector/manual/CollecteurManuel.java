
package mg.tanymada.agriculture.collector.manual;

import java.util.Map;

import mg.tanymada.agriculture.engine.profile.ProfilEnvironnemental;

public class CollecteurManuel {

    public ProfilEnvironnemental completer(
            ProfilEnvironnemental profil,
            Map<String, Double> mesuresManuelles) {

        if (profil == null) {
            throw new IllegalArgumentException(
                "Le profil environnemental est obligatoire."
            );
        }

        if (mesuresManuelles == null) {
            throw new IllegalArgumentException(
                "Les mesures manuelles sont obligatoires."
            );
        }

        for (Map.Entry<String, Double> entree
                : mesuresManuelles.entrySet()) {

            profil.ajouterMesureManuelle(
                entree.getKey(),
                entree.getValue()
            );
        }

        return profil;
    }
}
