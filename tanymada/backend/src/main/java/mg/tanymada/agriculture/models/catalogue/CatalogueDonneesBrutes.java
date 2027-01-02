package mg.tanymada.agriculture.models.catalogue;

import java.util.List;

public class CatalogueDonneesBrutes {

    private List<LigneCulture> lignesCultures;
    private List<LigneGroupe> lignesGroupes;
    private List<LigneTexture> lignesTextures;

    public CatalogueDonneesBrutes(
            List<LigneCulture> lignesCultures,
            List<LigneGroupe> lignesGroupes,
            List<LigneTexture> lignesTextures
    ) {
        this.lignesCultures = lignesCultures;
        this.lignesGroupes = lignesGroupes;
        this.lignesTextures = lignesTextures;
    }

    public List<LigneCulture> getLignesCultures() {
        return lignesCultures;
    }

    public List<LigneGroupe> getLignesGroupes() {
        return lignesGroupes;
    }

    public List<LigneTexture> getLignesTextures() {
        return lignesTextures;
    }
}