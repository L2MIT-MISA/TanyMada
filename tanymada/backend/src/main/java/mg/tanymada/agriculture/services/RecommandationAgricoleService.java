
package mg.tanymada.agriculture.services;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import mg.tanymada.agriculture.engine.profile.ProfilEnvironnemental;
import mg.tanymada.agriculture.engine.recommendation.EvaluationService;
import mg.tanymada.agriculture.engine.recommendation.ResultatClassement;
import mg.tanymada.agriculture.models.catalogue.CatalogueAgricole;

public class RecommandationAgricoleService {

    private static final int LIMITE_RECOMMANDATIONS = 9;

    private final CatalogueService catalogueService;
    private final EvaluationService evaluationService;

    public RecommandationAgricoleService(
            CatalogueService catalogueService,
            EvaluationService evaluationService) {

        this.catalogueService = catalogueService;
        this.evaluationService = evaluationService;
    }

    /**
     * Produit les recommandations agricoles à partir
     * d'un profil environnemental déjà constitué.
     */
    public ResultatClassement recommander(
            ProfilEnvironnemental profil)
            throws SQLException {

        if (profil == null) {
            throw new IllegalArgumentException(
                "Le profil environnemental est obligatoire."
            );
        }

        // 1. Charger le catalogue agricole.
        CatalogueAgricole catalogue =
            catalogueService.chargerCatalogueAgricole();

        // 2. Préparer les mesures exploitables par le moteur.
        Map<String, Double> mesuresTerrain =
            preparerMesures(profil);

        // 3. Évaluer les cultures et produire le classement.
        return evaluationService.evaluateAllCrops(
            mesuresTerrain,
            catalogue.getCultures(),
            catalogue.getGroupesCriteres(),
            catalogue.getCriteresEliminatoires(),
            LIMITE_RECOMMANDATIONS
        );
    }

    /**
     * Convertit le profil environnemental en mesures
     * directement exploitables par EvaluationService.
     *
     * Les données absentes ne sont pas transmises
     * comme des valeurs nulles.
     */
    private Map<String, Double> preparerMesures(
            ProfilEnvironnemental profil) {

        Map<String, Double> mesures = new LinkedHashMap<>();

        for (Map.Entry<String, Double> entree
                : profil.getMesures().entrySet()) {

            String indicateur = entree.getKey();
            Double valeur = entree.getValue();

            if (valeur != null && Double.isFinite(valeur)) {
                mesures.put(indicateur, valeur);
            }
        }

        return mesures;
    }
}
