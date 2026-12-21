package mg.tanymada.p2comptes.service;

import mg.tanymada.p2comptes.dao.UtilisateurDao;
import mg.tanymada.p2comptes.modele.Utilisateur;

import java.sql.SQLException;

/** PERSONNE 2 — règles de connexion (CIN + téléphone + code OTP). Le code OTP est FAUX pour le prototype. */
public class UtilisateurService {

    private static final String CODE_DEMO = "123456";
    private final UtilisateurDao dao = new UtilisateurDao();

    /** Vrai si le CIN et le téléphone correspondent à un compte (le "SMS" est simulé). */
    public boolean demanderCode(String cin, String telephone) throws SQLException {
        Utilisateur u = dao.findByCin(cin);
        return u != null && u.getTelephone().equals(telephone);
    }

    /** Retourne l'utilisateur si le code est bon, sinon null. */
    public Utilisateur verifier(String cin, String code) throws SQLException {
        Utilisateur u = dao.findByCin(cin);
        if (u == null || !CODE_DEMO.equals(code)) {
            return null;
        }
        return u;
    }
}
