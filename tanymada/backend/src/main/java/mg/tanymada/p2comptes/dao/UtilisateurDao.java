package mg.tanymada.p2comptes.dao;

import mg.tanymada.common.Database;
import mg.tanymada.p2comptes.modele.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** PERSONNE 2 — accès à la table « utilisateur ». */
public class UtilisateurDao {

    /** Retourne l'utilisateur ayant ce CIN, ou null s'il n'existe pas. */
    public Utilisateur findByCin(String cin) throws SQLException {
        String sql = "SELECT id, nom, cin, telephone, role FROM utilisateur WHERE cin = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cin);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Utilisateur u = new Utilisateur();
                u.setId(rs.getString("id"));
                u.setNom(rs.getString("nom"));
                u.setCin(rs.getString("cin"));
                u.setTelephone(rs.getString("telephone"));
                u.setRole(rs.getString("role"));
                return u;
            }
        }
    }

    // TODO P2 : findById, parcelles d'un propriétaire (GET /me/parcels), cohéritiers...
}
