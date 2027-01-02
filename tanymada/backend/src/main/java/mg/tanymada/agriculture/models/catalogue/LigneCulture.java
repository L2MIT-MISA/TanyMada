package mg.tanymada.agriculture.models.catalogue;

import java.math.BigDecimal;

public class LigneCulture {

    private String codeCulture;
    private String nomFr;
    private String description;
    private String codeCritere;

    private BigDecimal borneA;
    private BigDecimal borneB;
    private BigDecimal borneC;
    private BigDecimal borneD;

    private Boolean estEliminatoire;

    


    public LigneCulture(
            String codeCulture,
            String nomFr,
            String description, 
            String codeCritere,
            BigDecimal borneA,
            BigDecimal borneB,
            BigDecimal borneC,
            BigDecimal borneD,
            Boolean estEliminatoire
    ) {
        this.codeCulture = codeCulture;
        this.nomFr = nomFr;
        this.description = description;
        this.codeCritere = codeCritere;
        this.borneA = borneA;
        this.borneB = borneB;
        this.borneC = borneC;
        this.borneD = borneD;
        this.estEliminatoire = estEliminatoire;
    }

    public String getCodeCulture() {
        return codeCulture;
    }

    public String getNomFr() {
        return nomFr;
    }

    public String getCodeCritere() {
        return codeCritere;
    }

    public BigDecimal getBorneA() {
        return borneA;
    }

    public BigDecimal getBorneB() {
        return borneB;
    }

    public BigDecimal getBorneC() {
        return borneC;
    }

    public BigDecimal getBorneD() {
        return borneD;
    }

    public Boolean getEstEliminatoire() {
        return estEliminatoire;
    }

    public String getDescription() {
        return description;
    }

}