package mg.tanymada.common;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * COMMUN — connexion à la base PostgreSQL.
 * Les paramètres viennent de db.properties (propre à chaque personne, non versionné).
 * Utilisation dans un DAO :  try (Connection c = Database.getConnection()) { ... }
 * Pour passer à MySQL plus tard : changer le pilote (pom.xml), le driver ci-dessous et db.url.
 */
public final class Database {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = Database.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                    "db.properties introuvable : copie db.properties.example en db.properties (src/main/resources)");
            }
            CONFIG.load(in);
            Class.forName("org.postgresql.Driver");
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Database() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            CONFIG.getProperty("db.url"),
            CONFIG.getProperty("db.user"),
            CONFIG.getProperty("db.password"));
    }
}
