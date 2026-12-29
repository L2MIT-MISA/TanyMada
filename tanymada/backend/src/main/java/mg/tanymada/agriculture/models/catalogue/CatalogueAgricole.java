package mg.tanymada.agriculture.models.catalogue;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class CatalogueAgricole {

    private List<Culture> cultures;

    private Map<String, GroupeCriteres> groupesCriteres;

    private Set<String> criteresEliminatoires;

    private Map<String, Boolean> flagsEliminatoires;

    private Map<String, List<ExigenceTexture>> exigencesTextures;

    public CatalogueAgricole(
            List<Culture> cultures,
            Map<String, GroupeCriteres> groupesCriteres,
            Set<String> criteresEliminatoires,
            Map<String, Boolean> flagsEliminatoires,
            Map<String, List<ExigenceTexture>> exigencesTextures
    ) {
        this.cultures = cultures;
        this.groupesCriteres = groupesCriteres;
        this.criteresEliminatoires = criteresEliminatoires;
        this.flagsEliminatoires = flagsEliminatoires;
        this.exigencesTextures = exigencesTextures;
    }

    public List<Culture> getCultures() {
        return cultures;
    }

    public Map<String, GroupeCriteres> getGroupesCriteres() {
        return groupesCriteres;
    }

    public Set<String> getCriteresEliminatoires() {
        return criteresEliminatoires;
    }

    public Map<String, Boolean> getFlagsEliminatoires() {
        return flagsEliminatoires;
    }

    public Map<String, List<ExigenceTexture>> getExigencesTextures() {
        return exigencesTextures;
    }
}