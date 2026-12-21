package mg.tanymada.p3demandes.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.tanymada.common.Auth;
import mg.tanymada.common.JsonUtil;
import mg.tanymada.p3demandes.service.DemandeService;

import java.io.IOException;
import java.sql.SQLException;

/**
 * PERSONNE 3 — GET /api/v1/requests : mes demandes (connecté).
 * TODO P3 : doPost (déposer une demande) ; AgentServlet pour /api/v1/agent/requests (rôle agent).
 */
@WebServlet("/api/v1/requests/*")
public class DemandeServlet extends HttpServlet {

    private final DemandeService service = new DemandeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String userId = Auth.utilisateurId(req);
        if (userId == null) {
            JsonUtil.erreur(resp, 401, "Connexion requise");
            return;
        }
        try {
            JsonUtil.envoyer(resp, 200, service.mesDemandes(userId));
        } catch (SQLException e) {
            JsonUtil.erreur(resp, 500, "Erreur base de données : " + e.getMessage());
        }
    }
}
