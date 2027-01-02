package mg.tanymada.agriculture.models.catalogue;

import java.util.List;
import java.util.ArrayList;

public class Culture {

    private String code;
    private String nomFr;
    private String description;  
    private List<ExigenceCulture> exigences;

    public Culture(
            String code,
            String nomFr,
            String description,
            List<ExigenceCulture> exigences
    ) {
        this.code = code;
        this.nomFr = nomFr;
        this.description = description; 
        this.exigences = new ArrayList<>(exigences);
    }

    public String getCode() {
        return code;
    }

    public String getNomFr() {
        return nomFr;
    }

    public String getDescription() { 
        return description; 
    }   


    public List<ExigenceCulture> getExigences() {
        return exigences;
    }
}