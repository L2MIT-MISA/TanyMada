package mg.tanymada.agriculture.web.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import mg.tanymada.agriculture.api.exception.ApiExceptionHandler;

public abstract class JsonServlet extends HttpServlet {

    protected static final ObjectMapper MAPPER =
            creerObjectMapper();

    private static final int TAILLE_MAX_CORPS = 65536;

    private static ObjectMapper creerObjectMapper() {

        ObjectMapper mapper = new ObjectMapper();

        mapper.registerModule(new JavaTimeModule());

        mapper.disable(
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
        );

        mapper.enable(
                DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES
        );

        return mapper;
    }

    protected <T> T lireRequete(
            HttpServletRequest request,
            Class<T> type)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        StringBuilder contenu = new StringBuilder();

        try (BufferedReader lecteur = request.getReader()) {

            char[] tampon = new char[4096];
            int lus;

            while ((lus = lecteur.read(tampon)) != -1) {

                contenu.append(tampon, 0, lus);

                if (contenu.length() > TAILLE_MAX_CORPS) {
                    throw new IllegalArgumentException(
                            "Le corps de la requête dépasse la taille autorisée."
                    );
                }
            }
        }

        if (contenu.isEmpty()) {
            throw new IllegalArgumentException(
                    "Le corps JSON est obligatoire."
            );
        }

        try {
            return MAPPER.readValue(
                    contenu.toString(),
                    type
            );

        } catch (JsonProcessingException e) {

            throw new IllegalArgumentException(
                    "Le format JSON envoyé est invalide.",
                    e
            );
        }
    }

    protected void envoyerJson(
            HttpServletResponse response,
            int statut,
            Object donnees)
            throws IOException {

        response.setStatus(statut);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");

        MAPPER.writeValue(
                response.getOutputStream(),
                donnees
        );
    }

    protected void gererErreur(
            HttpServletRequest request,
            HttpServletResponse response,
            Exception erreur) {

        if (erreur instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }

        int statut =
                ApiExceptionHandler.determinerStatut(erreur);

        Map<String, Object> corps =
                ApiExceptionHandler.construireErreur(
                        erreur,
                        statut
                );

        getServletContext().log(
                "Erreur API sur " + request.getRequestURI(),
                erreur
        );

        try {
            envoyerJson(
                    response,
                    statut,
                    corps
            );

        } catch (IOException e) {
            getServletContext().log(
                    "Impossible d'envoyer la réponse d'erreur.",
                    e
            );
        }
    }
}