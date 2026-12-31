package mg.tanymada.common;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** COMMUN — lire / écrire du JSON dans les servlets. */
public final class JsonUtil {

    private static final Gson GSON = new Gson();

    private JsonUtil() { }

    /** Envoie un objet Java (ou une liste) en JSON avec le code HTTP donné. */
    public static void envoyer(HttpServletResponse resp, int status, Object corps) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(GSON.toJson(corps));
    }

    /** Envoie une erreur au format {"message": "..."} (attendu par le front). */
    public static void erreur(HttpServletResponse resp, int status, String message) throws IOException 
    {
        envoyer(resp, status, Map.of("message", message));
    }

    /** Lit le corps JSON de la requête et le transforme en objet Java. */
    public static <T> T lire(HttpServletRequest req, Class<T> type) throws IOException {
        req.setCharacterEncoding("UTF-8");
        return GSON.fromJson(req.getReader(), type);
    }
}
