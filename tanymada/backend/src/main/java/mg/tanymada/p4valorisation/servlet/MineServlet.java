package mg.tanymada.p4valorisation.servlet;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import mg.tanymada.common.JsonUtil;
import mg.tanymada.p4valorisation.modele.IndiceMinier;
import mg.tanymada.p4valorisation.service.MineService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/api/v1/mining/*")
public class MineServlet extends HttpServlet {

    private final MineService service = new MineService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String chemin = req.getPathInfo();   

        if (chemin == null || !chemin.equals("/indices")) {
            JsonUtil.erreur(resp, 404, "Route inconnue");
            return;
        }

        try {

            List<IndiceMinier> indices = service.tous();
            JsonUtil.envoyer(resp, 200, indices);

        } catch (SQLException e) 
        {
            JsonUtil.erreur(resp, 500, "Erreur base de données");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String chemin = req.getPathInfo();   //zone

        if (chemin == null || !chemin.equals("/zone")) {
            JsonUtil.erreur(resp, 404, "Route inconnue");
            return;
        }

        JsonObject corps = JsonUtil.lire(req, JsonObject.class);

        JsonArray tableauPolygone = corps.getAsJsonArray("polygone");

        /*if (tableauPolygone == null || tableauPolygone.size() < 3) 
        {
            JsonUtil.erreur(resp, 400, "Un polygone doit avoir au moins 3 points");
            return;
        }*/

        List<double[]> polygone = new ArrayList<>();
        for (JsonElement pointJson : tableauPolygone) 
        {
            JsonArray point = pointJson.getAsJsonArray();
            double longitude = point.get(0).getAsDouble();
            double latitude = point.get(1).getAsDouble();
            polygone.add(new double[]{longitude, latitude});
        }

        try {
            List<IndiceMinier> indicesDansLaZone = service.dansLaZone(polygone);

            Map<String, Object> reponse = Map.of(
                    "indices", indicesDansLaZone,
                    "avertissement", "Indices géologiques à titre informatif. "
                            + "Les ressources minières appartiennent à la Nation ; "
                            + "seule l'autorité compétente (BCMM) délivre les permis."
            );

            JsonUtil.envoyer(resp, 200, reponse);

        } catch (SQLException e) 
        {
            JsonUtil.erreur(resp, 500, "Erreur base de données");
        }
    }
}