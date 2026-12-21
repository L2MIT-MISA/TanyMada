package mg.tanymada.common;

import jakarta.servlet.http.HttpServletRequest;

/**
 * COMMUN — authentification de DÉPART (simplifiée) : le "token" est l'id de l'utilisateur.
 * Le front envoie  Authorization: Bearer u1.
 * La vraie sécurité (vérification en base, rôles, filtre) sera ajoutée plus tard par la Personne 2.
 */
public final class Auth {

    private Auth() { }

    /** Retourne l'id de l'utilisateur connecté, ou null s'il n'y a pas de token. */
    public static String utilisateurId(HttpServletRequest req) {
        String h = req.getHeader("Authorization");
        if (h == null || !h.startsWith("Bearer ")) {
            return null;
        }
        return h.substring("Bearer ".length());
    }
}
