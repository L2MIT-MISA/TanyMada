package mg.tanymada.p4valorisation.dao;

import mg.tanymada.common.Database;
import mg.tanymada.p4valorisation.modele.Annonce;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** PERSONNE 4 — accès à la table « annonce ». */
public class AnnonceDao {

    public List<Annonce> findNonRetirees() throws SQLException {
        String sql = "SELECT id, parcel_id, prix_ariary, statut FROM annonce WHERE statut <> 'retiree' ORDER BY id";
        List<Annonce> liste = new ArrayList<>();
        try ( Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) 
        {
            while (rs.next()) {
                Annonce a = new Annonce();
                a.setId(rs.getString("id"));
                a.setParcelId(rs.getString("parcel_id"));
                a.setPrixAriary(rs.getLong("prix_ariary"));
                a.setStatut(rs.getString("statut"));
                liste.add(a);
            }
        }
        return liste;
    }

    // TODO P4 : insert(Annonce a), update du statut (réservée / retirée)
}
