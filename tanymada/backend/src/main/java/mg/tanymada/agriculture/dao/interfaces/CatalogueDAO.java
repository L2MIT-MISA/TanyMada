package mg.tanymada.agriculture.dao.interfaces;

import mg.tanymada.agriculture.models.catalogue.CatalogueDonneesBrutes;

import java.sql.SQLException;

public interface CatalogueDAO {

    CatalogueDonneesBrutes chargerDonnees() throws SQLException;
}