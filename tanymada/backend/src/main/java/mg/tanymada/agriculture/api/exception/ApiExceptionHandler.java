package mg.tanymada.agriculture.api.exception;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ApiExceptionHandler {

    private ApiExceptionHandler() {
    }

    public static int determinerStatut(Throwable erreur) {

        if (erreur instanceof IllegalArgumentException) {
            return 400;
        }

        if (erreur instanceof IllegalStateException) {
            return 422;
        }

        if (erreur instanceof SQLException) {
            return 503;
        }

        if (erreur instanceof IOException) {
            return 502;
        }

        if (erreur instanceof InterruptedException) {
            return 503;
        }

        return 500;
    }

    public static Map<String, Object> construireErreur(
            Throwable erreur,
            int statut) {

        Map<String, Object> resultat =
                new LinkedHashMap<>();

        resultat.put("statut", "ERREUR");
        resultat.put("codeHttp", statut);

        resultat.put(
                "message",
                determinerMessage(erreur, statut)
        );

        resultat.put(
                "date",
                LocalDateTime.now()
        );

        return resultat;
    }

    private static String determinerMessage(
            Throwable erreur,
            int statut) {

        if (statut == 400 || statut == 422) {
            return erreur.getMessage();
        }

        if (statut == 502) {
            return "Une source de données externe n'a pas répondu correctement.";
        }

        if (statut == 503) {
            return "Un service nécessaire à l'analyse est temporairement indisponible.";
        }

        return "Une erreur interne est survenue.";
    }
}