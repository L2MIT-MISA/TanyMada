package mg.tanymada.p4valorisation.dao;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mg.tanymada.common.Database;
import mg.tanymada.p4valorisation.modele.IndiceMinier;


public class IndiceMinierDao {

    public List<IndiceMinier> findAll() throws SQLException {
        List<IndiceMinier> liste = new ArrayList<>();
        String sql = "SELECT id, nom, substance, longitude, latitude, statut, source "
                   + "FROM indice_minier";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                IndiceMinier indice = new IndiceMinier();
                indice.setId(rs.getString("id"));
                indice.setNom(rs.getString("nom"));
                indice.setSubstance(rs.getString("substance"));
                indice.setLongitude(rs.getDouble("longitude"));
                indice.setLatitude(rs.getDouble("latitude"));
                indice.setStatut(rs.getString("statut"));
                indice.setSource(rs.getString("source"));
                liste.add(indice);
            }
        }

        return liste;
    }
}



/*Prends AnnonceDao.findNonRetirees() comme modèle.
Fonction à écrire : List<IndiceMinier> findAll()
SQL : un SELECT de tes colonnes, sans WHERE.
Piège : pour un NUMERIC, utilise rs.getDouble("longitude"), pas getString.*/