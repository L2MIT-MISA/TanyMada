package mg.tanymada.agriculture.integrations.soil;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.io.StringReader;

public class SoilGridsWcsDemo {

    private static final String BASE_URL =
            "https://maps.isric.org/mapserv?map=/map/";

    private static final String[] PROPRIETES = {
        "phh2o",
        "clay",
        "sand",
        "silt",
        "soc",
        "bdod"
    };

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       TEST DES SERVICES SOILGRIDS");
        System.out.println("========================================");

        Map<String, Boolean> resultats = new LinkedHashMap<>();

        for (String propriete : PROPRIETES) {

            System.out.println("\nPropriété : " + propriete);

            try {
                String xml = recupererCapabilities(propriete);

                Document document = analyserXML(xml);

                NodeList couvertures = document.getElementsByTagNameNS(
                        "*", "CoverageId"
                );

                if (couvertures.getLength() == 0) {
                    couvertures = document.getElementsByTagNameNS(
                            "*", "CoverageSummary"
                    );
                }

                System.out.println("Nombre de couvertures : "
                        + couvertures.getLength());

                boolean trouve = false;

                for (int i = 0; i < couvertures.getLength(); i++) {

                    String identifiant =
                            couvertures.item(i).getTextContent().trim();

                    if (identifiant.isEmpty()) {
                        continue;
                    }

                    System.out.println(" - " + identifiant);

                    if (identifiant.contains("0-5cm")
                            && identifiant.contains("Q0.5")) {
                        trouve = true;
                    }
                }

                resultats.put(propriete, trouve);

                System.out.println("Couverture 0-5cm Q0.5 : "
                        + (trouve ? "DISPONIBLE" : "NON TROUVEE"));

            } catch (Exception e) {

                resultats.put(propriete, false);

                System.err.println("ERREUR : " + e.getMessage());
            }
        }

        System.out.println("\n========================================");
        System.out.println("             BILAN");
        System.out.println("========================================");

        for (Map.Entry<String, Boolean> entree : resultats.entrySet()) {

            System.out.println(
                    entree.getKey() + " : "
                    + (entree.getValue() ? "OK" : "ECHEC")
            );
        }
    }

    private static String recupererCapabilities(String propriete)
            throws Exception {

        String url = BASE_URL + propriete
                + ".map&SERVICE=WCS"
                + "&VERSION=2.0.0"
                + "&REQUEST=GetCapabilities";

        HttpRequest requete = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/xml")
                .GET()
                .build();

        HttpResponse<String> reponse = CLIENT.send(
                requete,
                HttpResponse.BodyHandlers.ofString()
        );

        if (reponse.statusCode() != 200) {
            throw new RuntimeException(
                    "HTTP " + reponse.statusCode()
            );
        }

        String contenu = reponse.body();

        if (!contenu.contains("Coverage")
                && !contenu.contains("coverage")) {
            throw new RuntimeException(
                    "Réponse WCS inattendue : " +
                    contenu.substring(0, Math.min(300, contenu.length()))
            );
        }

        return contenu;
    }

    private static Document analyserXML(String xml)
            throws Exception {

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(true);

        factory.setFeature(
                XMLConstants.FEATURE_SECURE_PROCESSING,
                true
        );

        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );

        factory.setAttribute(
                XMLConstants.ACCESS_EXTERNAL_DTD,
                ""
        );

        factory.setAttribute(
                XMLConstants.ACCESS_EXTERNAL_SCHEMA,
                ""
        );

        DocumentBuilder builder = factory.newDocumentBuilder();

        return builder.parse(
                new InputSource(new StringReader(xml))
        );
    }
}