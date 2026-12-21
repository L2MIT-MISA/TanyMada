package mg.tanymada.p1carte.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mg.tanymada.p1carte.dao.ParcelleDao;
import mg.tanymada.p1carte.modele.Parcelle;

import java.sql.SQLException;

/** PERSONNE 1 — logique métier : ici, fabriquer le GeoJSON de la carte (sans le propriétaire !). */
public class ParcelleService {

    private final ParcelleDao dao = new ParcelleDao();

    public JsonObject coucheParcelles() throws SQLException {
        JsonArray features = new JsonArray();
        for (Parcelle p : dao.findAll()) {
            JsonObject props = new JsonObject();
            props.addProperty("id", p.getId());
            props.addProperty("commune", p.getCommune());
            props.addProperty("surfaceHa", p.getSurfaceHa());
            props.addProperty("statut", p.getStatut());
            props.addProperty("source", p.getSource());
            props.addProperty("dateSource", p.getDateSource());
            props.addProperty("fiabilite", p.getFiabilite());
            props.addProperty("approximatif", p.isApproximatif());
            // ownerId volontairement absent : donnée nominative, jamais en public

            JsonObject feature = new JsonObject();
            feature.addProperty("type", "Feature");
            feature.add("geometry", JsonParser.parseString(p.getGeometrieGeojson()));
            feature.add("properties", props);
            features.add(feature);
        }
        JsonObject collection = new JsonObject();
        collection.addProperty("type", "FeatureCollection");
        collection.add("features", features);
        return collection;
    }

    // TODO P1 : résumé public d'une parcelle, filtres, "Fanilo" (feu vert/orange/rouge)
}
