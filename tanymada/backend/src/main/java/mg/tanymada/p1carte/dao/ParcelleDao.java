package mg.tanymada.p1carte.dao;

import mg.tanymada.common.Database;
import mg.tanymada.p1carte.modele.Parcelle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** PERSONNE 1 — accès à la table « parcelle » (SQL uniquement, pas de logique métier ici). */
public class ParcelleDao {

    public List<Parcelle> findAll() throws SQLException {
        String sql = "SELECT id, commune, surface_ha, statut, source, date_source, fiabilite, "
                   + "approximatif, owner_id, geometrie_geojson FROM parcelle";
        List<Parcelle> liste = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Parcelle p = new Parcelle();
                p.setId(rs.getString("id"));
                p.setCommune(rs.getString("commune"));
                p.setSurfaceHa(rs.getDouble("surface_ha"));
                p.setStatut(rs.getString("statut"));
                p.setSource(rs.getString("source"));
                p.setDateSource(rs.getString("date_source"));
                p.setFiabilite(rs.getString("fiabilite"));
                p.setApproximatif(rs.getBoolean("approximatif"));
                p.setOwnerId(rs.getString("owner_id"));
                p.setGeometrieGeojson(rs.getString("geometrie_geojson"));
                liste.add(p);
            }
        }
        return liste;
    }

    // TODO P1 : findById(String id), findByCommune(...), findByStatut(...)
}
