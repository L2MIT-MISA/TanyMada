package mg.tanymada.p1carte.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.tanymada.common.JsonUtil;
import mg.tanymada.p1carte.service.ParcelleService;

import java.io.IOException;
import java.sql.SQLException;

/**
 * PERSONNE 1 — GET /api/v1/layers/parcels  (carte). Public.
 * L'adresse est déclarée ici avec @WebServlet : pas de web.xml partagé, donc pas de conflit.
 * TODO P1 : ajouter un autre servlet pour /api/v1/parcels/{id}/summary
 */
@WebServlet("/api/v1/layers/*")
public class CoucheServlet extends HttpServlet {

    private final ParcelleService service = new ParcelleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            JsonUtil.envoyer(resp, 200, service.coucheParcelles());
        } catch (SQLException e) {
            JsonUtil.erreur(resp, 500, "Erreur base de données : " + e.getMessage());
        }
    }
}
