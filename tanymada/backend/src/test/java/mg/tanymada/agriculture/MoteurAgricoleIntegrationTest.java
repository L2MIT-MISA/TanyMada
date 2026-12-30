/*
package mg.tanymada.agriculture;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import mg.tanymada.agriculture.engine.scoring.*;
import mg.tanymada.agriculture.engine.recommendation.*;
import mg.tanymada.agriculture.models.catalogue.*;

public class MoteurAgricoleIntegrationTest {

    /*
     * DONNEES DU TERRAIN
     *//*
    private Map<String, Double> creerMesuresTerrain() {

        Map<String, Double> mesures = new LinkedHashMap<>();

        mesures.put("temperature_moyenne", 27.0);
        mesures.put("pluviometrie_annuelle", 1600.0);
        mesures.put("ph", 5.35);
        mesures.put("altitude", 650.0);

        return mesures;
    }

    /*
     * GROUPES DE CRITERES
     *//*
    private Map<String, GroupeCriteres> creerGroupesCriteres() {

        Map<String, GroupeCriteres> groupes = new LinkedHashMap<>();

        groupes.put(
                "climat",
                new GroupeCriteres(
                        new BigDecimal("0.30"),
                        Arrays.asList(
                                "temperature_moyenne",
                                "pluviometrie_annuelle"
                        )
                )
        );

        groupes.put(
                "sol",
                new GroupeCriteres(
                        new BigDecimal("0.25"),
                        Arrays.asList("ph")
                )
        );

        groupes.put(
                "relief",
                new GroupeCriteres(
                        new BigDecimal("0.15"),
                        Arrays.asList("altitude")
                )
        );

        groupes.put(
                "eau",
                new GroupeCriteres(
                        new BigDecimal("0.15"),
                        Arrays.asList("disponibilite_eau")
                )
        );

        groupes.put(
                "accessibilite",
                new GroupeCriteres(
                        new BigDecimal("0.15"),
                        Arrays.asList("accessibilite")
                )
        );

        return groupes;
    }

    /*
     * CRITERES ELIMINATOIRES
     *//*
    private Set<String> creerCriteresEliminatoires() {

        Set<String> criteres = new LinkedHashSet<>();

        criteres.add("temperature_moyenne");
        criteres.add("pluviometrie_annuelle");
        criteres.add("altitude");

        return criteres;
    }

    /*
     * CONSTRUCTION DES EXIGENCES D'UNE CULTURE
     *//*
    private ExigenceCulture exigence(
            String code,
            String a,
            String b,
            String c,
            String d) {

        return new ExigenceCulture(
                code,
                new BigDecimal(a),
                new BigDecimal(b),
                new BigDecimal(c),
                new BigDecimal(d)
        );
    }

    /*
     * CONSTRUCTION D'UNE CULTURE
     *//*
    private Culture creerCulture(
            String code,
            String nom,
            List<ExigenceCulture> exigences) {

        return new Culture(code, nom, exigences);
    }

    /*
     * CATALOGUE COMPLET EN MEMOIRE
     *//*
    private List<Culture> creerCatalogue() {

        List<Culture> cultures = new ArrayList<>();

        // 1. Riz irrigue : score attendu = 77.14 %

        List<ExigenceCulture> exigencesRiz = new ArrayList<>();

        exigencesRiz.add(exigence(
                "temperature_moyenne",
                "10", "18", "25", "35"
        ));

        exigencesRiz.add(exigence(
                "pluviometrie_annuelle",
                "300", "800", "1200", "2200"
        ));

        exigencesRiz.add(exigence(
                "ph",
                "4", "5.5", "7", "8.5"
        ));

        exigencesRiz.add(exigence(
                "altitude",
                "0", "100", "500", "1000"
        ));

        cultures.add(creerCulture(
                "riz_irrigue",
                "Riz irrigué",
                exigencesRiz
        ));

        // 2. Mais : score attendu = 90 %

        List<ExigenceCulture> exigencesMais = new ArrayList<>();

        exigencesMais.add(exigence(
                "temperature_moyenne",
                "0", "10", "26", "36"
        ));

        exigencesMais.add(exigence(
                "pluviometrie_annuelle",
                "500", "1000", "1500", "2500"
        ));

        exigencesMais.add(exigence(
                "ph",
                "4", "5.5", "6", "7"
        ));

        exigencesMais.add(exigence(
                "altitude",
                "0", "100", "600", "1100"
        ));

        cultures.add(creerCulture(
                "mais",
                "Maïs",
                exigencesMais
        ));

        // 3. Culture bloquee : score plafonne a 20 %

        List<ExigenceCulture> exigencesCultureBloquee =
                new ArrayList<>();

        exigencesCultureBloquee.add(exigence(
                "temperature_moyenne",
                "0", "5", "10", "20"
        ));

        exigencesCultureBloquee.add(exigence(
                "pluviometrie_annuelle",
                "300", "800", "1200", "2200"
        ));

        exigencesCultureBloquee.add(exigence(
                "ph",
                "4", "5.5", "7", "8.5"
        ));

        exigencesCultureBloquee.add(exigence(
                "altitude",
                "0", "100", "500", "1000"
        ));

        cultures.add(creerCulture(
                "culture_bloquee",
                "Culture bloquée",
                exigencesCultureBloquee
        ));

        // 4. Culture sans aucune mesure disponible

        List<ExigenceCulture> exigencesNonEvaluees =
                new ArrayList<>();

        exigencesNonEvaluees.add(exigence(
                "drainage",
                "0", "1", "2", "3"
        ));

        cultures.add(creerCulture(
                "culture_non_evaluable",
                "Culture non évaluable",
                exigencesNonEvaluees
        ));

        return cultures;
    }

    /*
     * CONFIGURATION DES FLAGS ELIMINATOIRES
     *//*
    private Map<String, Boolean> creerFlagsEliminatoires() {

        Map<String, Boolean> flags = new LinkedHashMap<>();

        flags.put("temperature_moyenne", true);
        flags.put("pluviometrie_annuelle", true);
        flags.put("ph", false);
        flags.put("altitude", true);

        return flags;
    }

    /*
     * TEST COMPLET DU MOTEUR AGRICOLE
     *//*
    @Test
    public void testerSequenceCompleteDuMoteur() {

        System.out.println("\n======================================");
        System.out.println(" TEST D'INTEGRATION DU MOTEUR AGRICOLE");
        System.out.println("======================================\n");

        // ETAPE 1 : DONNEES

        Map<String, Double> mesuresTerrain =
                creerMesuresTerrain();

        Map<String, GroupeCriteres> groupes =
                creerGroupesCriteres();

        Set<String> criteresEliminatoires =
                creerCriteresEliminatoires();

        List<Culture> catalogue = creerCatalogue();

        System.out.println("[OK] Donnees du terrain chargees.");
        System.out.println("[OK] Groupes de criteres charges.");
        System.out.println("[OK] Catalogue : " + catalogue.size() + " cultures.");

        // ETAPE 2 : EVALUATION ET CLASSEMENT

        EvaluationService evaluationService =
                new EvaluationService();

        ResultatClassement resultat =
                evaluationService.evaluateAllCrops(
                        mesuresTerrain,
                        catalogue,
                        groupes,
                        criteresEliminatoires,
                        9
                );

        assertNotNull(resultat);

        assertEquals(3, resultat.getClassementComplet().size());
        assertEquals(1, resultat.getCulturesNonEvaluees().size());
        assertEquals(3, resultat.getRecommandations().size());

        System.out.println("\n[OK] Evaluation de toutes les cultures.");
        System.out.println("[OK] Classement effectue.");

        // ETAPE 3 : VERIFICATION DES SCORES INDIVIDUELS

        Map<String, ResultatCulture> resultatsParCode =
                new LinkedHashMap<>();

        for (ResultatCulture culture : resultat.getClassementComplet()) {
            resultatsParCode.put(culture.getCodeCulture(), culture);
        }

        ResultatCulture riz = resultatsParCode.get("riz_irrigue");
        ResultatCulture mais = resultatsParCode.get("mais");
        ResultatCulture bloquee = resultatsParCode.get("culture_bloquee");

        assertNotNull(riz);
        assertNotNull(mais);
        assertNotNull(bloquee);

        // Maïs : tous les critères doivent obtenir 0.9.

        assertEquals(
                0.9,
                mais.getScoresCriteres().get("temperature_moyenne"),
                0.0001
        );

        assertEquals(
                0.9,
                mais.getScoresCriteres().get("pluviometrie_annuelle"),
                0.0001
        );

        // Riz : 0.8, 0.6, 0.9 et 0.7.

        assertEquals(
                0.8,
                riz.getScoresCriteres().get("temperature_moyenne"),
                0.0001
        );

        assertEquals(
                0.6,
                riz.getScoresCriteres().get("pluviometrie_annuelle"),
                0.0001
        );

        assertEquals(
                0.9,
                riz.getScoresCriteres().get("ph"),
                0.0001
        );

        assertEquals(
                0.7,
                riz.getScoresCriteres().get("altitude"),
                0.0001
        );

        // Culture bloquée : température hors des limites.

        assertEquals(
                0.0,
                bloquee.getScoresCriteres().get("temperature_moyenne"),
                0.0001
        );

        System.out.println("[OK] Scores individuels conformes.");

        // ETAPE 4 : VERIFICATION DES SCORES GLOBAUX

        assertEquals(90.0, mais.getScoreBrut(), 0.01);
        assertEquals(90.0, mais.getScoreFinal(), 0.01);

        assertEquals(77.14, riz.getScoreBrut(), 0.01);
        assertEquals(77.14, riz.getScoreFinal(), 0.01);

        assertEquals(60.0, bloquee.getScoreBrut(), 0.01);
        assertEquals(20.0, bloquee.getScoreFinal(), 0.01);

        assertEquals(0.7, riz.getPoidsTotalUtilise(), 0.0001);

        assertTrue(
                bloquee.getCriteresBloquants()
                        .contains("temperature_moyenne")
        );

        System.out.println("[OK] Scores globaux conformes.");
        System.out.println("[OK] Plafonnement eliminatoire conforme.");

        // ETAPE 5 : VERIFICATION DU CLASSEMENT

        List<ResultatCulture> classement =
                resultat.getClassementComplet();

        assertEquals("mais", classement.get(0).getCodeCulture());
        assertEquals("riz_irrigue", classement.get(1).getCodeCulture());
        assertEquals("culture_bloquee", classement.get(2).getCodeCulture());

        assertEquals(1, mais.getClassement());
        assertEquals(2, riz.getClassement());
        assertEquals(3, bloquee.getClassement());

        assertEquals(
                "culture_non_evaluable",
                resultat.getCulturesNonEvaluees()
                        .get(0)
                        .getCodeCulture()
        );

        System.out.println("[OK] Classement conforme.");
        System.out.println("[OK] Culture non evaluable correctement separee.");

        // ETAPE 6 : CONSTRUCTION DES RAPPORTS

        RapportService rapportService = new RapportService();

        Map<String, Boolean> flags =
                creerFlagsEliminatoires();

        List<ExigenceTexture> exigencesTexture =
                new ArrayList<>();

        exigencesTexture.add(
                new ExigenceTexture(
                        1001,
                        "Oryza sativa",
                        Arrays.asList("medium"),
                        Arrays.asList("light"),
                        "OPTIMAL",
                        "Profil de texture de test"
                )
        );

        RapportCulture rapportRiz =
                rapportService.construireRapportCulture(
                        riz,
                        flags,
                        "medium soil",
                        exigencesTexture
                );

        // Correction : heavy n'est ni optimale ni toleree.
        RapportCulture rapportMais =
                rapportService.construireRapportCulture(
                        mais,
                        flags,
                        "heavy",
                        exigencesTexture
                );

        RapportCulture rapportBloquee =
                rapportService.construireRapportCulture(
                        bloquee,
                        flags,
                        "heavy",
                        exigencesTexture
                );

        // VERIFICATION DES RAPPORTS

        assertEquals("riz_irrigue", rapportRiz.getCodeCulture());

        assertEquals(
                "EVALUEE",
                rapportRiz.getStatutEvaluation()
        );

        assertEquals(
                "OPTIMALE",
                rapportRiz.getCompatibiliteTexture()
        );

        assertEquals(
                "BLOQUEE",
                rapportBloquee.getStatutEvaluation()
        );

        assertTrue(
                rapportBloquee.getCriteresBloquants()
                        .contains("temperature_moyenne")
        );

        // Vérification réelle de la compatibilité du maïs.
        assertEquals(
                "NON_REPERTORIEE",
                rapportMais.getCompatibiliteTexture()
        );

        // Vérification de la compatibilité de la culture bloquée.
        assertEquals(
                "NON_REPERTORIEE",
                rapportBloquee.getCompatibiliteTexture()
        );

        System.out.println("[OK] Rapports agricoles construits.");
        System.out.println("[OK] Interprétation des critères conforme.");
        System.out.println("[OK] Compatibilité des textures conforme.");

        // ETAPE 7 : AFFICHAGE DES RESULTATS

        System.out.println("\n======================================");
        System.out.println(" RESULTATS DU CLASSEMENT");
        System.out.println("======================================");

        for (ResultatCulture culture : classement) {

            System.out.println(
                    culture.getClassement()
                    + ". "
                    + culture.getCodeCulture()
                    + " | Brut : "
                    + culture.getScoreBrut()
                    + " % | Final : "
                    + culture.getScoreFinal()
                    + " %"
            );
        }

        System.out.println("\n======================================");
        System.out.println(" RAPPORT DU RIZ IRRIGUE");
        System.out.println("======================================");

        System.out.println(
                "Score brut : " + rapportRiz.getScoreBrut()
        );

        System.out.println(
                "Score final : " + rapportRiz.getScoreFinal()
        );

        System.out.println(
                "Statut : " + rapportRiz.getStatutEvaluation()
        );

        System.out.println(
                "Texture : " + rapportRiz.getCompatibiliteTexture()
        );

        System.out.println(
                "Scores groupes : " + rapportRiz.getScoresGroupes()
        );

        System.out.println(
                "Facteurs limitants : " + rapportRiz.getFacteursLimitants()
        );

        System.out.println("\n======================================");
        System.out.println(" TOUS LES TESTS SONT PASSES");
        System.out.println("======================================\n");
    }
}*/
