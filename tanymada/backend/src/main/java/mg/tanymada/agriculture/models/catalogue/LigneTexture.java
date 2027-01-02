package mg.tanymada.agriculture.models.catalogue;

import java.util.List;

public class LigneTexture {

    private String codeCulture;
    private Integer ecoportcode;
    private String nomScientifique;

    private List<String> texturesOptimales;
    private List<String> texturesTolerees;

    private String statut;
    private String note;

    public LigneTexture(
            String codeCulture,
            Integer ecoportcode,
            String nomScientifique,
            List<String> texturesOptimales,
            List<String> texturesTolerees,
            String statut,
            String note
    ) {
        this.codeCulture = codeCulture;
        this.ecoportcode = ecoportcode;
        this.nomScientifique = nomScientifique;
        this.texturesOptimales = texturesOptimales;
        this.texturesTolerees = texturesTolerees;
        this.statut = statut;
        this.note = note;
    }

    public String getCodeCulture() {
        return codeCulture;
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