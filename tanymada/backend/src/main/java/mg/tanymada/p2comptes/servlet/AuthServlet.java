package mg.tanymada.p2comptes.servlet;

import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.tanymada.common.JsonUtil;
import mg.tanymada.p2comptes.modele.Utilisateur;
import mg.tanymada.p2comptes.service.UtilisateurService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * PERSONNE 2 — POST /api/v1/auth/otp   {cin, telephone}
 *              POST /api/v1/auth/verify {cin, code}  → {token, nom, role}
 * TODO P2 : servlet MeServlet pour GET /api/v1/me/parcels (mes terrains)
 */
@WebServlet("/api/v1/auth/*")
public class AuthServlet extends HttpServlet {

    private final UtilisateurService service = new UtilisateurService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getPathInfo();            // "/otp" ou "/verify"
        JsonObject body = JsonUtil.lire(req, JsonObject.class);
        try {
            if ("/otp".equals(action)) {
                boolean ok = service.demanderCode(body.get("cin").getAsString(), body.get("telephone").getAsString());
                if (!ok) {
                    JsonUtil.erreur(resp, 404, "CIN ou téléphone inconnu");
                    return;
                }
                JsonUtil.envoyer(resp, 200, Map.of("message", "Code envoyé (démo : 123456)"));
            } else if ("/verify".equals(action)) {
                Utilisateur u = service.verifier(body.get("cin").getAsString(), body.get("code").getAsString());
                if (u == null) {
                    JsonUtil.erreur(resp, 401, "Code invalide");
                    return;
                }
                JsonUtil.envoyer(resp, 200, Map.of("token", u.getId(), "nom", u.getNom(), "role", u.getRole()));
            } else {
                JsonUtil.erreur(resp, 404, "Route inconnue");
            }
        } catch (SQLException e) {
            JsonUtil.erreur(resp, 500, "Erreur base de données : " + e.getMessage());
        }
    }
}
