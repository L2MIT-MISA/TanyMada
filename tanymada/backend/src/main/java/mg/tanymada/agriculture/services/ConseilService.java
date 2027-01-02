package mg.tanymada.agriculture.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import mg.tanymada.agriculture.engine.recommendation.ResultatCulture;
import mg.tanymada.agriculture.engine.scoring.CritereNonEvalue;

/**
 * Génère des conseils contextuels selon les facteurs limitants
 * d'une culture.
 */
public class ConseilService {

    private static final double SEUIL_FACTEUR_LIMITANT = 0.7;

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
     * <p>
     * Les facteurs limitants sont recalculés depuis scoresCriteres
     * (seuil : score &lt; 0.7), comme dans ClassementMapper.
     */
    public List<String> conseilsPour(ResultatCulture culture) {

        List<String> conseils = new ArrayList<>();

        if (culture == null) {
            return conseils;
        }

        // 1. Facteurs limitants (critères évalués avec score < 0.7)
        Map<String, Double> scores = culture.getScoresCriteres();
        if (scores != null) {
            for (Map.Entry<String, Double> e : scores.entrySet()) {
                Double score = e.getValue();
                if (score != null
                        && score < SEUIL_FACTEUR_LIMITANT) {
                    conseils.add(conseilPour(e.getKey()));
                }
            }
        }

        // 2. Critères non évalués (donnée manquante)
        List<CritereNonEvalue> nonEvalues =
                culture.getCriteresNonEvalues();
        if (nonEvalues != null) {
            for (CritereNonEvalue cn : nonEvalues) {
                conseils.add(
                    "Mesurez " + cn.getCritere()
                    + " pour affiner la recommandation."
                );
            }
        }

        return conseils;
    }
}