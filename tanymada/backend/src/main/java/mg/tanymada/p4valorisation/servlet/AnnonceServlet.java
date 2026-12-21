package mg.tanymada.p4valorisation.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.tanymada.common.JsonUtil;
import mg.tanymada.p4valorisation.service.AnnonceService;

import java.io.IOException;
import java.sql.SQLException;

/**
 * PERSONNE 4 — GET /api/v1/listings : annonces visibles (public).
 * TODO P4 : doPost ; ConseilServlet (/api/v1/agriculture/*) ; MineServlet (/api/v1/mining/*)
 */
@WebServlet("/api/v1/listings/*")
public class AnnonceServlet extends HttpServlet {

    private final AnnonceService service = new AnnonceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            JsonUtil.envoyer(resp, 200, service.annoncesVisibles());
        } catch (SQLException e) {
            JsonUtil.erreur(resp, 500, "Erreur base de données : " + e.getMessage());
        }
    }
}
