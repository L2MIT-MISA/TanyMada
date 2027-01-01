package mg.tanymada.agriculture.api.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


import mg.tanymada.agriculture.api.dto.ClassementDTO;
import mg.tanymada.agriculture.api.dto.ClassementMapper;

import mg.tanymada.agriculture.api.dto.AnalysePersonnelleRequest;
import mg.tanymada.agriculture.api.dto.AnalyseRequest;
import mg.tanymada.agriculture.api.dto.AnalyseResponse;

import mg.tanymada.agriculture.collector.automatic.CollecteurAutomatique;
import mg.tanymada.agriculture.collector.manual.CollecteurManuel;

import mg.tanymada.agriculture.dao.impl.CatalogueDAOImpl;

import mg.tanymada.agriculture.engine.profile.ProfilEnvironnemental;
import mg.tanymada.agriculture.engine.recommendation.EvaluationService;
import mg.tanymada.agriculture.engine.recommendation.ResultatClassement;

import mg.tanymada.agriculture.models.catalogue.CatalogueAgricole;
import mg.tanymada.agriculture.models.catalogue.GroupeCriteres;

import mg.tanymada.agriculture.services.CatalogueService;

public class AnalyseApiService {

    private static final int LIMITE_RECOMMANDATIONS = 9;

    /** Nombre minimum de jours de la période analysée. */
    private static final long DUREE_MINIMALE_JOURS = 365;

    private final CollecteurAutomatique collecteurAutomatique;
    private final CollecteurManuel collecteurManuel;

    private final CatalogueAgricole catalogue;

    private final EvaluationService evaluationService;

    public AnalyseApiService() throws SQLException {

        this.collecteurAutomatique = new CollecteurAutomatique();
        this.collecteurManuel = new CollecteurManuel();

        CatalogueService catalogueService =
                new CatalogueService(new CatalogueDAOImpl());

        this.catalogue =
                catalogueService.chargerCatalogueAgricole();

        this.evaluationService = new EvaluationService();

        if (catalogue == null
                || catalogue.getCultures() == null
                || catalogue.getCultures().isEmpty()) {

            throw new IllegalStateException(
                    "Le catalogue agricole est vide ou indisponible."
            );
        }
    }

    /**
     * Analyse à partir des coordonnées géographiques.
     */
    public AnalyseResponse analyserLocalisation(
            AnalyseRequest requete)
            throws Exception {

        validerRequete(requete);

        ProfilEnvironnemental profil =
                collecteurAutomatique.collecter(
                        requete.getLatitude(),
                        requete.getLongitude(),
                        requete.getDateDebut(),
                        requete.getDateFin()
                );

        return construireAnalyse(profil, "LOCALISATION");
    }

    /**
     * Analyse à partir des coordonnées et des mesures
     * fournies par l'utilisateur.
     */
    public AnalyseResponse analyserPersonnel(
            AnalysePersonnelleRequest requete)
            throws Exception {

        validerRequete(requete);

        if (requete.getMesures() == null
                || requete.getMesures().isEmpty()) {

            throw new IllegalArgumentException(
                    "Au moins une mesure personnelle est obligatoire."
            );
        }

        ProfilEnvironnemental profil =
                collecteurAutomatique.collecter(
                        requete.getLatitude(),
                        requete.getLongitude(),
                        requete.getDateDebut(),
                        requete.getDateFin()
                );

        collecteurManuel.completer(profil, requete.getMesures());

        if (requete.getTextureSol() != null
                && !requete.getTextureSol().isBlank()) {

            profil.ajouterTextureSol(
                    requete.getTextureSol(),
                    "SAISIE_MANUELLE"
            );
        }

        return construireAnalyse(profil, "PERSONNELLE");
    }

    /**
     * Valide les données communes aux deux parcours.
     * <p>
     * CORRECTION BUG #16 : la période n'est plus forcément
     * une année civile exacte. On accepte toute période
     * couvrant au moins 365 jours et ne dépassant pas aujourd'hui.
     */
    private void validerRequete(AnalyseRequest requete) {

        if (requete == null) {
            throw new IllegalArgumentException(
                    "Le corps de la requête est obligatoire."
            );
        }

        double latitude = requete.getLatitude();
        double longitude = requete.getLongitude();

        if (!Double.isFinite(latitude)
                || latitude < -90
                || latitude > 90) {
            throw new IllegalArgumentException("Latitude invalide.");
        }

        if (!Double.isFinite(longitude)
                || longitude < -180
                || longitude > 180) {
            throw new IllegalArgumentException("Longitude invalide.");
        }

        LocalDate debut = requete.getDateDebut();
        LocalDate fin = requete.getDateFin();

        if (debut == null || fin == null) {
            throw new IllegalArgumentException(
                    "Les dates sont obligatoires."
            );
        }

        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La date de début doit précéder la date de fin."
            );
        }

        if (debut.isBefore(LocalDate.of(1940, 1, 1))) {
            throw new IllegalArgumentException(
                    "La période ne peut pas commencer avant 1940."
            );
        }

        if (fin.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La période ne peut pas se terminer dans le futur."
            );
        }

        long jours = ChronoUnit.DAYS.between(debut, fin) + 1;

        if (jours < DUREE_MINIMALE_JOURS) {
            throw new IllegalArgumentException(
                    "La période doit couvrir au moins "
                    + DUREE_MINIMALE_JOURS + " jours."
            );
        }
    }

    /**
     * Exécute le moteur agricole et prépare la réponse.
     */
    private AnalyseResponse construireAnalyse(
            ProfilEnvironnemental profil,
            String mode) {

        Map<String, Double> mesures = profil.getMesures();

        ResultatClassement classement =
                evaluationService.evaluateAllCrops(
                        mesures,
                        catalogue.getCultures(),
                        catalogue.getGroupesCriteres(),
                        catalogue.getCriteresEliminatoires(),
                        catalogue.getExigencesTextures(),
                        profil.getTextureSol(),
                        LIMITE_RECOMMANDATIONS
                );

        AnalyseResponse reponse = new AnalyseResponse();

        reponse.setStatut("SUCCES");
        reponse.setMode(mode);

        reponse.setLatitude(profil.getLatitude());
        reponse.setLongitude(profil.getLongitude());

        reponse.setDateDebut(profil.getDateDebut());
        reponse.setDateFin(profil.getDateFin());

        reponse.setDateAnalyse(LocalDateTime.now());

        reponse.setMesures(mesures);
        reponse.setSources(profil.getSources());

        reponse.setCriteresManquants(
                determinerCriteresManquants(mesures)
        );

        reponse.setClassement(ClassementMapper.versDTO(classement));

        System.out.println(
                "[AnalyseApiService] Analyse " + mode + " terminée : "
                + (classement.getRecommandations() == null
                    ? 0 : classement.getRecommandations().size())
                + " recommandation(s), "
                + (classement.getCulturesAConfirmer() == null
                    ? 0 : classement.getCulturesAConfirmer().size())
                + " à confirmer."
        );

        return reponse;
    }

    /**
     * Identifie les critères présents dans le catalogue
     * mais absents du profil environnemental.
     */
    private List<String> determinerCriteresManquants(
            Map<String, Double> mesures) {

        Set<String> tousLesCriteres = new LinkedHashSet<>();

        for (GroupeCriteres groupe
                : catalogue.getGroupesCriteres().values()) {

            if (groupe == null || groupe.getCriteres() == null) {
                continue;
            }

            tousLesCriteres.addAll(groupe.getCriteres());
        }

        List<String> manquants = new ArrayList<>();

        for (String critere : tousLesCriteres) {
            if (!mesures.containsKey(critere)
                    || mesures.get(critere) == null) {
                manquants.add(critere);
            }
        }

        return manquants;
    }
}