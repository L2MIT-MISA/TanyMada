package mg.tanymada.agriculture.models.catalogue;

import java.math.BigDecimal;

public class LigneGroupe {

    private String codeGroupe;
    private BigDecimal poids;
    private String codeCritere;

    public LigneGroupe(
            String codeGroupe,
            BigDecimal poids,
            String codeCritere
    ) {
        this.codeGroupe = codeGroupe;
        this.poids = poids;
        this.codeCritere = codeCritere;
    }

    public String getCodeGroupe() {
        return codeGroupe;
    }

    public BigDecimal getPoids() {
        return poids;
    }

    public String getCodeCritere() {
        return codeCritere;
    }
}