package mg.tanymada.agriculture.web.servlet;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mg.tanymada.agriculture.api.dto.AnalyseRequest;
import mg.tanymada.agriculture.api.service.AnalyseApiService;
import mg.tanymada.agriculture.api.service.ApiServiceProvider;

@WebServlet("/api/analyse/localisation")
public class AnalyseLocalisationServlet extends JsonServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        try {

            AnalyseRequest requete =
                    lireRequete(
                            request,
                            AnalyseRequest.class
                    );

            AnalyseApiService service =
                    ApiServiceProvider.obtenir(
                            getServletContext()
                    );

            envoyerJson(
                    response,
                    HttpServletResponse.SC_OK,
                    service.analyserLocalisation(requete)
            );

        } catch (Exception e) {
            gererErreur(request, response, e);
        }
    }
}