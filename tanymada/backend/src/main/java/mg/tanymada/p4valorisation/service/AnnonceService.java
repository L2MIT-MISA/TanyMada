package mg.tanymada.p4valorisation.service;

import mg.tanymada.p4valorisation.dao.AnnonceDao;
import mg.tanymada.p4valorisation.modele.Annonce;

import java.sql.SQLException;
import java.util.List;

/** PERSONNE 4 — logique métier des annonces. */
public class AnnonceService {

    private final AnnonceDao dao = new AnnonceDao();

    public List<Annonce> annoncesVisibles() throws SQLException {
        return dao.findNonRetirees();
    }

    // TODO P4 : publier(...) avec règles : terrain titré/certifié, propriétaire, une seule annonce active
    // TODO P4 : conseil agricole (GET /agriculture/advice) et indices miniers (GET /mining/indices)
}
