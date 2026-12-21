package mg.tanymada.p3demandes.service;

import mg.tanymada.p3demandes.dao.DemandeDao;
import mg.tanymada.p3demandes.modele.Demande;

import java.sql.SQLException;
import java.util.List;

/** PERSONNE 3 — logique métier des demandes (ex : motif obligatoire en cas de rejet). */
public class DemandeService {

    private final DemandeDao dao = new DemandeDao();

    public List<Demande> mesDemandes(String utilisateurId) throws SQLException {
        return dao.findByDemandeur(utilisateurId);
    }

    // TODO P3 : deposer(...), traiter(id, etape, motif) avec règle "motif obligatoire si rejetée"
}
