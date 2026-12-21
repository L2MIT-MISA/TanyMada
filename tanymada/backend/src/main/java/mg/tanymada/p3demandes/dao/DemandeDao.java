package mg.tanymada.p3demandes.dao;

import mg.tanymada.common.Database;
import mg.tanymada.p3demandes.modele.Demande;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** PERSONNE 3 — accès à la table « demande ». */
public class DemandeDao {

    public List<Demande> findByDemandeur(String demandeurId) throws SQLException {
        String sql = "SELECT id, type, demandeur_id, parcel_id, message, etape, motif "
                   + "FROM demande WHERE demandeur_id = ? ORDER BY id";
        List<Demande> liste = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, demandeurId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Demande d = new Demande();
                    d.setId(rs.getString("id"));
                    d.setType(rs.getString("type"));
                    d.setDemandeurId(rs.getString("demandeur_id"));
                    d.setParcelId(rs.getString("parcel_id"));
                    d.setMessage(rs.getString("message"));
                    d.setEtape(rs.getString("etape"));
                    d.setMotif(rs.getString("motif"));
                    liste.add(d);
                }
            }
        }
        return liste;
    }

    // TODO P3 : insert(Demande d), findAll() pour l'agent, updateEtape(id, etape, motif)
}
