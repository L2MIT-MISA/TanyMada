
package mg.tanymada.agriculture.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final Dotenv dotenv = Dotenv.configure()
            .directory(System.getProperty(
                    "tanymada.env.dir", "."
            ))
            .ignoreIfMissing()
            .load();

    private DatabaseConnection() {
    }

    private static String lireConfiguration(String nom) {

        // Priorité aux véritables variables d'environnement
        String valeur = System.getenv(nom);

        if (valeur == null || valeur.isBlank()) {
            valeur = dotenv.get(nom);
        }

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalStateException(
                    "Configuration manquante : " + nom
            );
        }

        return valeur;
    }

    public static Connection ouvrirConnexion()
            throws SQLException {

        try {
            String host = lireConfiguration("PGHOST");
            String port = lireConfiguration("PGPORT");
            String database = lireConfiguration("PGDATABASE");
            String user = lireConfiguration("PGUSER");
            String password = lireConfiguration("PGPASSWORD");

            String url = "jdbc:postgresql://"
                    + host + ":" + port + "/" + database;

            try {
                    Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                     "Pilote JDBC PostgreSQL introuvable dans le classpath.",
                    e
                );
            }
            return DriverManager.getConnection(
                    url,
                    user,
                    password
            );

        } catch (IllegalStateException erreur) {

            throw new SQLException(
                    "Configuration PostgreSQL invalide.",
                    erreur
            );

        } catch (SQLException erreur) {

            throw new SQLException(
                    "Impossible de se connecter à PostgreSQL.",
                    erreur
            );
        }
    }
}
