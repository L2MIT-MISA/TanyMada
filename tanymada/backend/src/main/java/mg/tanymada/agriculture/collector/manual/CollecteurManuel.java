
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

            String indicateur = entree.getKey();
            Double valeur = entree.getValue();

            if (indicateur == null || indicateur.isBlank()) {
                throw new IllegalArgumentException(
                    "Un indicateur manuel possède un nom invalide."
                );
            }

            if (valeur == null || !Double.isFinite(valeur)) {
                throw new IllegalArgumentException(
                    "Valeur manuelle invalide pour : " + indicateur
                );
            }

            profil.ajouterMesure(
                indicateur,
                valeur,
                "SAISIE_MANUELLE"
            );
        }

        return profil;
    }
}
