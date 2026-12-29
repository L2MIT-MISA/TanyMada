package mg.tanymada.agriculture.models.catalogue;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

public class GroupeCriteres {

    private BigDecimal poids;
    private List<String> criteres;

    public GroupeCriteres(
            BigDecimal poids,
            List<String> criteres
    ) {
        this.poids = poids;
        this.criteres = new ArrayList<>(criteres);
    }

    public BigDecimal getPoids() {
        return poids;
    }

    public List<String> getCriteres() {
        return criteres;
    }
}