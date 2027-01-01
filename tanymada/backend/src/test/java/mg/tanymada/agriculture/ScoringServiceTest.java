package mg.tanymada.agriculture.engine.scoring;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoringServiceTest {

    private final ScoringService scoring = new ScoringService();

    // ================================================================
    // scoringTrapezoidal
    // ================================================================

    @Test
    @DisplayName("Trapèze normal : bornes a<b<c<d")
    void trapezeNormal() {
        double score = scoring.scoringTrapezoidal(25, 10, 20, 30, 40);
        assertEquals(1.0, score, 0.001, "25 est dans [20,30]");

        assertEquals(0.5, scoring.scoringTrapezoidal(15, 10, 20, 30, 40), 0.001);
        assertEquals(0.5, scoring.scoringTrapezoidal(35, 10, 20, 30, 40), 0.001);
        assertEquals(0.0, scoring.scoringTrapezoidal(5, 10, 20, 30, 40), 0.001);
        assertEquals(0.0, scoring.scoringTrapezoidal(45, 10, 20, 30, 40), 0.001);
    }

    @Test
    @DisplayName("Altitude : demi-trapèze [0,0,1800,1800] → 0 au-delà de 1800")
    void altitudeDemiTrapeze() {
        // Cas actuel de votre BDD : ananas [0,0,1800,1800]
        assertEquals(1.0,
                scoring.scoringTrapezoidal(1000, 0, 0, 1800, 1800),
                0.001, "1000m : optimal");

        assertEquals(1.0,
                scoring.scoringTrapezoidal(1800, 0, 0, 1800, 1800),
                0.001, "1800m : limite encore optimale");

        // ⚠️ CORRECTION : au-delà de 1800, score = 0.0 (éliminatoire)
        assertEquals(0.0,
                scoring.scoringTrapezoidal(2000, 0, 0, 1800, 1800),
                0.001, "2000m : au-delà du max → 0");

        assertEquals(0.0,
                scoring.scoringTrapezoidal(3000, 0, 0, 1800, 1800),
                0.001, "3000m : éliminatoire");
    }

    @Test
    @DisplayName("Sisal [0,0,1800,2000] : décroissance linéaire après c")
    void sisalTrapezeNormal() {
        assertEquals(1.0, scoring.scoringTrapezoidal(1800, 0, 0, 1800, 2000), 0.001);
        assertEquals(0.5, scoring.scoringTrapezoidal(1900, 0, 0, 1800, 2000), 0.001);
        assertEquals(0.0, scoring.scoringTrapezoidal(2000, 0, 0, 1800, 2000), 0.001);
    }

    @Test
    @DisplayName("Validation : bornes mal ordonnées → exception")
    void bornesInvalides() {
        assertThrows(IllegalArgumentException.class,
                () -> scoring.scoringTrapezoidal(25, 30, 20, 30, 40));
    }
}