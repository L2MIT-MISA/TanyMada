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

    protected static final ObjectMapper MAPPER = creerObjectMapper();

    /** Taille maximale du corps en OCTETS (pas en chars). */
    private static final int TAILLE_MAX_CORPS_OCTETS = 65536;

    /**
     * Origine autorisée pour CORS.
     * <p>
     * DEV uniquement : "*" autorise tout le monde.
     * En production, restreindre à l'origine du frontend
     * (ex: "https://tanymada.mg").
     */
    private static final String CORS_ORIGIN = "*";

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

    // ================================================================
    // CORS
    // ================================================================

    private void ajouterHeadersCors(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", CORS_ORIGIN);
        response.setHeader(
                "Access-Control-Allow-Methods",
                "GET, POST, OPTIONS"
        );
        response.setHeader(
                "Access-Control-Allow-Headers",
                "Content-Type, Accept"
        );
        response.setHeader(
                "Access-Control-Max-Age",
                "3600"
        );
    }

    /**
     * Réponse au préflight CORS.
     * <p>
     * Sans ceci, un POST avec Content-Type: application/json
     * depuis un autre domaine/port échoue avec 405.
     */
    @Override
    protected void doOptions(
            HttpServletRequest request,
            HttpServletResponse response) {

        ajouterHeadersCors(response);
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    // ================================================================
    // Lecture / écriture JSON
    // ================================================================

    protected <T> T lireRequete(
            HttpServletRequest request,
            Class<T> type)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        // Vérification rapide via Content-Length si disponible.
        int longueurAnnoncee = request.getContentLength();
        if (longueurAnnoncee > TAILLE_MAX_CORPS_OCTETS) {
            throw new IllegalArgumentException(
                    "Le corps de la requête dépasse la taille autorisée "
                    + "(" + TAILLE_MAX_CORPS_OCTETS + " octets)."
            );
        }

        StringBuilder contenu = new StringBuilder();
        int octetsLus = 0;

        try (BufferedReader lecteur = request.getReader()) {

            char[] tampon = new char[4096];
            int lus;

            while ((lus = lecteur.read(tampon)) != -1) {

                contenu.append(tampon, 0, lus);

                // Approximation : 1 char UTF-16 = 2 octets
                // (majore pour être strict).
                octetsLus += lus * 2;

                if (octetsLus > TAILLE_MAX_CORPS_OCTETS * 3) {
                    // Tolérance 3x pour les chars UTF-16
                    // représentant des caractères 1-octet.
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
            return MAPPER.readValue(contenu.toString(), type);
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

        ajouterHeadersCors(response);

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
                ApiExceptionHandler.construireErreur(erreur, statut);

        getServletContext().log(
                "Erreur API sur " + request.getRequestURI(),
                erreur
        );

        try {
            envoyerJson(response, statut, corps);
        } catch (IOException e) {
            getServletContext().log(
                    "Impossible d'envoyer la réponse d'erreur.",
                    e
            );
        }
    }
}