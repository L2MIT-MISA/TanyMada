package mg.tanymada.agriculture.services;

import mg.tanymada.agriculture.engine.recommendation.ResultatCulture;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Génère des conseils contextuels selon les facteurs limitants
 * d'une culture.
 */
public class ConseilService {

    private static final Map<String, String> MESSAGES_CRITERE = Map.of(
        "temperature_moyenne",
        "La température de votre terrain est un peu fraîche pour cette culture. "
        + "Envisagez un paillage ou une variété plus résistante au froid.",

        "pluviometrie_annuelle",
        "La pluviométrie de votre terrain est insuffisante ou trop faible pour "
        + "cette culture. Envisagez l''irrigation ou une culture moins gourmande en eau.",

        "ph",
        "Le pH de votre sol n''est pas optimal pour cette culture. "
        + "Envisagez un amendement (chaux pour augmenter, soufre pour baisser).",

        "texture_sol",
        "La texture du sol n''est pas idéale. Envisagez un apport de matière "
        + "organique (compost) ou un drainage si le sol est trop argileux.",

        "altitude",
        "L''altitude de votre terrain est en limite de la plage optimale. "
        + "Envisagez une variété adaptée à cette altitude."
    );

    private static final String MESSAGE_DEFAUT =
        "Vérifiez les conditions locales avant de planter.";

    /**
     * Retourne un conseil pour un facteur limitant.
     */
    public String conseilPour(String codeCritere) {
        return MESSAGES_CRITERE.getOrDefault(codeCritere, MESSAGE_DEFAUT);
    }

    /**
     * Retourne tous les conseils pour une culture.
     */
    public List<String> conseilsPour(ResultatCulture culture) {
        List<String> conseils = new ArrayList<>();

        if (culture.getFacteursLimitants() != null) {
            for (String critere : culture.getFacteursLimitants()) {
                conseils.add(conseilPour(critere));
            }
        }

        if (culture.getCriteresNonEvalues() != null) {
            for (var cn : culture.getCriteresNonEvalues()) {
                conseils.add("Mesurez " + cn.getCritere()
                    + " pour affiner la recommandation.");
            }
        }

        return conseils;
    }
}