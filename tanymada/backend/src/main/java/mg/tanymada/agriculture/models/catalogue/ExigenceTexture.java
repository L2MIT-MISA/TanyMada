package mg.tanymada.agriculture.models.catalogue;

import java.util.List;
import java.util.ArrayList;

public class ExigenceTexture {

    private Integer ecoportcode;
    private String nomScientifique;

    private List<String> texturesOptimales;
    private List<String> texturesTolerees;

    private String statut;
    private String note;

    public ExigenceTexture(
            Integer ecoportcode,
            String nomScientifique,
            List<String> texturesOptimales,
            List<String> texturesTolerees,
            String statut,
            String note
    ) {
        this.ecoportcode = ecoportcode;
        this.nomScientifique = nomScientifique;

        this.texturesOptimales = texturesOptimales == null
                ? new ArrayList<>()
                : new ArrayList<>(texturesOptimales);

        this.texturesTolerees = texturesTolerees == null
                ? new ArrayList<>()
                : new ArrayList<>(texturesTolerees);

        this.statut = statut;
        this.note = note;
    }

    public Integer getEcoportcode() {
        return ecoportcode;
    }

    public String getNomScientifique() {
        return nomScientifique;
    }

    public List<String> getTexturesOptimales() {
        return texturesOptimales;
    }

    public List<String> getTexturesTolerees() {
        return texturesTolerees;
    }

    public String getStatut() {
        return statut;
    }

    public String getNote() {
        return note;
    }
}