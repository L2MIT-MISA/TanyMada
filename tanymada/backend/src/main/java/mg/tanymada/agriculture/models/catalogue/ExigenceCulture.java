package mg.tanymada.agriculture.models.catalogue;

import java.math.BigDecimal;

public class ExigenceCulture {

    private String codeCritere;

    private BigDecimal borneA;
    private BigDecimal borneB;
    private BigDecimal borneC;
    private BigDecimal borneD;

    public ExigenceCulture(
            String codeCritere,
            BigDecimal borneA,
            BigDecimal borneB,
            BigDecimal borneC,
            BigDecimal borneD
    ) {
        this.codeCritere = codeCritere;
        this.borneA = borneA;
        this.borneB = borneB;
        this.borneC = borneC;
        this.borneD = borneD;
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
}