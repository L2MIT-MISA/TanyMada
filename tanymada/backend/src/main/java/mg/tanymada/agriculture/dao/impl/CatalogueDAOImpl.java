
package mg.tanymada.agriculture.dao.impl;

import mg.tanymada.agriculture.config.DatabaseConnection;
import mg.tanymada.agriculture.dao.interfaces.CatalogueDAO;

import mg.tanymada.agriculture.models.catalogue.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Array;

import java.util.ArrayList;
import java.util.List;

public class CatalogueDAOImpl implements CatalogueDAO {

    private static final String REQUETE_CULTURES = """
        WITH cultures_selectionnees AS (
            SELECT c.id, c.code, c.nom_fr
            FROM agriculture.cultures c
            JOIN agriculture.exigences_cultures ec
                ON ec.culture_id = c.id
            JOIN agriculture.criteres cr
                ON cr.id = ec.critere_id
            WHERE c.active = TRUE
              AND cr.code IN (
                  'temperature_moyenne',
                  'pluviometrie_annuelle',
                  'ph',
                  'altitude'
              )
            GROUP BY c.id, c.code, c.nom_fr
            HAVING COUNT(DISTINCT cr.code) = 4
            ORDER BY c.code
            LIMIT 50
        )
        SELECT
            cs.code AS code_culture,
            cs.nom_fr,
            cr.code AS code_critere,
            ec.borne_a,
            ec.borne_b,
            ec.borne_c,
            ec.borne_d,
            ec.est_eliminatoire
        FROM cultures_selectionnees cs
        JOIN agriculture.exigences_cultures ec
            ON ec.culture_id = cs.id
        JOIN agriculture.criteres cr
            ON cr.id = ec.critere_id
        ORDER BY cs.code, cr.id
        """;


    private static final String REQUETE_GROUPES = """
        SELECT
            gc.code AS code_groupe,
            gc.poids,
            cr.code AS code_critere
        FROM agriculture.groupes_criteres gc
        LEFT JOIN agriculture.criteres cr
            ON cr.groupe_id = gc.id
        ORDER BY gc.id, cr.id
        """;


    private static final String REQUETE_TEXTURES = """
        WITH cultures_selectionnees AS (
            SELECT c.id, c.code
            FROM agriculture.cultures c
            JOIN agriculture.exigences_cultures ec
                ON ec.culture_id = c.id
            JOIN agriculture.criteres cr
                ON cr.id = ec.critere_id
            WHERE c.active = TRUE
              AND cr.code IN (
                  'temperature_moyenne',
                  'pluviometrie_annuelle',
                  'ph',
                  'altitude'
              )
            GROUP BY c.id, c.code
            HAVING COUNT(DISTINCT cr.code) = 4
            ORDER BY c.code
            LIMIT 50
        )
        SELECT
            c.code AS code_culture,
            et.ecoportcode,
            et.nom_scientifique,
            et.textures_optimales,
            et.textures_tolerees,
            et.statut,
            et.note
        FROM cultures_selectionnees c
        LEFT JOIN agriculture.exigences_textures_cultures et
            ON et.culture_id = c.id
        ORDER BY c.code, et.ecoportcode
        """;


    @Override
    public CatalogueDonneesBrutes chargerDonnees()
            throws SQLException {

        try (Connection connexion =
                     DatabaseConnection.ouvrirConnexion()) {

            List<LigneCulture> cultures =
                    chargerCultures(connexion);

            List<LigneGroupe> groupes =
                    chargerGroupes(connexion);

            List<LigneTexture> textures =
                    chargerTextures(connexion);

            return new CatalogueDonneesBrutes(
                    cultures,
                    groupes,
                    textures
            );
        }
    }


    private List<LigneCulture> chargerCultures(
            Connection connexion
    ) throws SQLException {

        List<LigneCulture> lignes = new ArrayList<>();

        try (PreparedStatement ps =
                     connexion.prepareStatement(REQUETE_CULTURES);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LigneCulture ligne = new LigneCulture(
                        rs.getString("code_culture"),
                        rs.getString("nom_fr"),
                        rs.getString("code_critere"),
                        rs.getBigDecimal("borne_a"),
                        rs.getBigDecimal("borne_b"),
                        rs.getBigDecimal("borne_c"),
                        rs.getBigDecimal("borne_d"),
                        rs.getObject(
                                "est_eliminatoire",
                                Boolean.class
                        )
                );

                lignes.add(ligne);
            }
        }

        return lignes;
    }


    private List<LigneGroupe> chargerGroupes(
            Connection connexion
    ) throws SQLException {

        List<LigneGroupe> lignes = new ArrayList<>();

        try (PreparedStatement ps =
                     connexion.prepareStatement(REQUETE_GROUPES);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LigneGroupe ligne = new LigneGroupe(
                        rs.getString("code_groupe"),
                        rs.getBigDecimal("poids"),
                        rs.getString("code_critere")
                );

                lignes.add(ligne);
            }
        }

        return lignes;
    }


    private List<LigneTexture> chargerTextures(
            Connection connexion
    ) throws SQLException {

        List<LigneTexture> lignes = new ArrayList<>();

        try (PreparedStatement ps =
                     connexion.prepareStatement(REQUETE_TEXTURES);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LigneTexture ligne = new LigneTexture(
                        rs.getString("code_culture"),
                        (Integer) rs.getObject("ecoportcode"),
                        rs.getString("nom_scientifique"),
                        lireTableau(rs, "textures_optimales"),
                        lireTableau(rs, "textures_tolerees"),
                        rs.getString("statut"),
                        rs.getString("note")
                );

                lignes.add(ligne);
            }
        }

        return lignes;
    }


    private List<String> lireTableau(
            ResultSet rs,
            String colonne
    ) throws SQLException {

        Array tableau = rs.getArray(colonne);

        List<String> valeurs = new ArrayList<>();

        if (tableau == null) {
            return valeurs;
        }

        try {
            Object[] elements = (Object[]) tableau.getArray();

            for (Object element : elements) {

                if (element != null) {
                    valeurs.add(element.toString());
                }
            }

        } finally {
            tableau.free();
        }

        return valeurs;
    }
}
