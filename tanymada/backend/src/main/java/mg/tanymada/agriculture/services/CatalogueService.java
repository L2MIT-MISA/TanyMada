
package mg.tanymada.agriculture.services;

import mg.tanymada.agriculture.dao.interfaces.CatalogueDAO;

import mg.tanymada.agriculture.models.catalogue.*;

import java.sql.SQLException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class CatalogueService {

    private CatalogueDAO catalogueDAO;


    public CatalogueService(CatalogueDAO catalogueDAO) {
        this.catalogueDAO = catalogueDAO;
    }


    /**
     * Charge le catalogue agricole depuis PostgreSQL
     * et prépare les données pour le moteur agricole.
     */
    public CatalogueAgricole chargerCatalogueAgricole()
            throws SQLException {

        CatalogueDonneesBrutes donnees =
                catalogueDAO.chargerDonnees();

        return preparerDonneesCatalogue(donnees);
    }


    /**
     * Transforme les données brutes en structures
     * directement utilisables par le moteur agricole.
     */
    public CatalogueAgricole preparerDonneesCatalogue(
            CatalogueDonneesBrutes donnees
    ) {

        Map<String, Culture> cultures = new LinkedHashMap<>();

        Map<String, GroupeCriteres> groupesCriteres =
                new LinkedHashMap<>();

        Map<String, List<ExigenceTexture>> exigencesTextures =
                new LinkedHashMap<>();

        Map<String, Boolean> flagsEliminatoires =
                new LinkedHashMap<>();


        // ==========================================
        // 1. Cultures et exigences numériques
        // ==========================================

        for (LigneCulture ligne : donnees.getLignesCultures()) {

            String codeCulture = ligne.getCodeCulture();

            if (!cultures.containsKey(codeCulture)) {

                Culture culture = new Culture(
                        codeCulture,
                        ligne.getNomFr(),
                        new ArrayList<>()
                );

                cultures.put(codeCulture, culture);
            }

            String codeCritere = ligne.getCodeCritere();

            if (codeCritere == null) {
                continue;
            }

            ExigenceCulture exigence = new ExigenceCulture(
                    codeCritere,
                    ligne.getBorneA(),
                    ligne.getBorneB(),
                    ligne.getBorneC(),
                    ligne.getBorneD()
            );

            cultures.get(codeCulture)
                    .getExigences()
                    .add(exigence);


            // Vérification du statut éliminatoire.

            Boolean eliminatoire = ligne.getEstEliminatoire();

            if (eliminatoire == null) {

                throw new IllegalStateException(
                        "Statut éliminatoire invalide pour "
                                + codeCritere + "."
                );
            }

            if (flagsEliminatoires.containsKey(codeCritere)) {

                Boolean ancienStatut =
                        flagsEliminatoires.get(codeCritere);

                if (!ancienStatut.equals(eliminatoire)) {

                    throw new IllegalStateException(
                            "Statut éliminatoire incohérent pour "
                                    + codeCritere + "."
                    );
                }

            } else {

                flagsEliminatoires.put(
                        codeCritere,
                        eliminatoire
                );
            }
        }


        // ==========================================
        // 2. Critères éliminatoires
        // ==========================================

        Set<String> criteresEliminatoires =
                new LinkedHashSet<>();

        for (String code : flagsEliminatoires.keySet()) {

            if (flagsEliminatoires.get(code)) {
                criteresEliminatoires.add(code);
            }
        }


        // ==========================================
        // 3. Groupes et critères
        // ==========================================

        for (LigneGroupe ligne : donnees.getLignesGroupes()) {

            String codeGroupe = ligne.getCodeGroupe();

            if (!groupesCriteres.containsKey(codeGroupe)) {

                GroupeCriteres groupe = new GroupeCriteres(
                        ligne.getPoids(),
                        new ArrayList<>()
                );

                groupesCriteres.put(codeGroupe, groupe);
            }

            String codeCritere = ligne.getCodeCritere();

            if (codeCritere != null) {

                List<String> criteres =
                        groupesCriteres.get(codeGroupe)
                                .getCriteres();

                if (!criteres.contains(codeCritere)) {
                    criteres.add(codeCritere);
                }
            }
        }


        // ==========================================
        // 4. Exigences de texture
        // ==========================================

        for (LigneTexture ligne : donnees.getLignesTextures()) {

            String codeCulture = ligne.getCodeCulture();

            Integer ecoportcode = ligne.getEcoportcode();

            if (ecoportcode == null) {
                continue;
            }

            if (!exigencesTextures.containsKey(codeCulture)) {

                exigencesTextures.put(
                        codeCulture,
                        new ArrayList<>()
                );
            }

            ExigenceTexture exigence = new ExigenceTexture(
                    ecoportcode,
                    ligne.getNomScientifique(),
                    ligne.getTexturesOptimales(),
                    ligne.getTexturesTolerees(),
                    ligne.getStatut(),
                    ligne.getNote()
            );

            exigencesTextures.get(codeCulture).add(exigence);
        }


        // ==========================================
        // 5. Construction du catalogue final
        // ==========================================

        List<Culture> listeCultures =
                new ArrayList<>(cultures.values());


        return new CatalogueAgricole(
                listeCultures,
                groupesCriteres,
                criteresEliminatoires,
                flagsEliminatoires,
                exigencesTextures
        );
    }
}
