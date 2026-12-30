package mg.tanymada.agriculture.web.servlet;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/health")
public class HealthServlet extends JsonServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        Map<String, Object> resultat =
                new LinkedHashMap<>();

        resultat.put("statut", "OPERATIONNEL");
        resultat.put("application", "TanyMada Agriculture");
        resultat.put("date", LocalDateTime.now());

        envoyerJson(
                response,
                HttpServletResponse.SC_OK,
                resultat
        );
    }
}