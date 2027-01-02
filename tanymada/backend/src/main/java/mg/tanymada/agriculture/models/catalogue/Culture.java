package mg.tanymada.agriculture.models.catalogue;

import java.util.List;
import java.util.ArrayList;

public class Culture {

    private String code;
    private String nomFr;
    private List<ExigenceCulture> exigences;

    public Culture(
            String code,
            String nomFr,
            List<ExigenceCulture> exigences
    ) {
        this.code = code;
        this.nomFr = nomFr;
        this.exigences = new ArrayList<>(exigences);
    }

    public String getCode() {
        return code;
    }

    public String getNomFr() {
        return nomFr;
    }

    public List<ExigenceCulture> getExigences() {
        return exigences;
    }
}