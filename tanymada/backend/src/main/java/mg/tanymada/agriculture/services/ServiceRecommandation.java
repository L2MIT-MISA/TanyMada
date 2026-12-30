
package mg.tanymada.agriculture.services;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

import mg.tanymada.agriculture.collector.automatic.CollecteurAutomatique;
import mg.tanymada.agriculture.collector.manual.CollecteurManuel;
import mg.tanymada.agriculture.engine.profile.ProfilEnvironnemental;
import mg.tanymada.agriculture.engine.recommendation.EvaluationService;
import mg.tanymada.agriculture.engine.recommendation.ResultatClassement;
import mg.tanymada.agriculture.models.catalogue.CatalogueAgricole;
import mg.tanymada.agriculture.dao.impl.CatalogueDAOImpl;


public class ServiceRecommandation {

    private static final int NOMBRE_RECOMMANDATIONS = 9;

    private final CollecteurAutomatique collecteurAutomatique;
    private final CollecteurManuel collecteurManuel;
    private final CatalogueService catalogueService;
    private final EvaluationService evaluationService;

    public ServiceRecommandation() {
        this.collecteurAutomatique = new CollecteurAutomatique();
        this.collecteurManuel = new CollecteurManuel();
        this.catalogueService = new CatalogueService(new CatalogueDAOImpl());
        this.evaluationService = new EvaluationService();
    }

    public ServiceRecommandation(
            CollecteurAutomatique collecteurAutomatique,
            CollecteurManuel collecteurManuel,
            CatalogueService catalogueService,
            EvaluationService evaluationService) {

        if (collecteurAutomatique == null
                || collecteurManuel == null
                || catalogueService == null
                || evaluationService == null) {

            throw new IllegalArgumentException(
                "Les dépendances du service sont obligatoires."
            );
        }

        this.collecteurAutomatique = collecteurAutomatique;
        this.collecteurManuel = collecteurManuel;
        this.catalogueService = catalogueService;
        this.evaluationService = evaluationService;
    }

    public ResultatClassement recommander(
            double latitude,
            double longitude,
            LocalDate dateDebut,
            LocalDate dateFin,
            Map<String, Double> mesuresManuelles)
            throws IOException, InterruptedException, SQLException {

        // 1. Acquisition automatique
        ProfilEnvironnemental profil =
            collecteurAutomatique.collecter(
                latitude,
                longitude,
                dateDebut,
                dateFin
            );

        // 2. Compléments ou corrections manuelles
        if (mesuresManuelles != null
                && !mesuresManuelles.isEmpty()) {

            profil = collecteurManuel.completer(
                profil,
                mesuresManuelles
            );
        }

        // 3. Chargement du catalogue agricole
        CatalogueAgricole catalogue =
            catalogueService.chargerCatalogueAgricole();

        if (catalogue == null
                || catalogue.getCultures() == null
                || catalogue.getCultures().isEmpty()) {

            throw new IllegalStateException(
                "Le catalogue agricole ne contient aucune culture."
            );
        }

        // 4. Évaluation et classement des cultures
        ResultatClassement resultat =
            evaluationService.evaluateAllCrops(
                profil.getMesures(),
                catalogue.getCultures(),
                catalogue.getGroupesCriteres(),
                catalogue.getCriteresEliminatoires(),
                NOMBRE_RECOMMANDATIONS
            );

        if (resultat == null) {
            throw new IllegalStateException(
                "Le moteur n'a retourné aucun résultat."
            );
        }

        return resultat;
    }
}
