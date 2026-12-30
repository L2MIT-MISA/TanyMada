package mg.tanymada.agriculture.web.servlet;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mg.tanymada.agriculture.api.dto.AnalysePersonnelleRequest;
import mg.tanymada.agriculture.api.service.AnalyseApiService;
import mg.tanymada.agriculture.api.service.ApiServiceProvider;

@WebServlet("/api/analyse/personnelle")
public class AnalysePersonnelleServlet extends JsonServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        try {

            AnalysePersonnelleRequest requete =
                    lireRequete(
                            request,
                            AnalysePersonnelleRequest.class
                    );

            AnalyseApiService service =
                    ApiServiceProvider.obtenir(
                            getServletContext()
                    );

            envoyerJson(
                    response,
                    HttpServletResponse.SC_OK,
                    service.analyserPersonnel(requete)
            );

        } catch (Exception e) {
            gererErreur(request, response, e);
        }
    }
}