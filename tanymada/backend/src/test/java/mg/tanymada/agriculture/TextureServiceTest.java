package mg.tanymada.agriculture.engine.recommendation;

import java.util.List;

import mg.tanymada.agriculture.models.catalogue.ExigenceTexture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextureServiceTest {

    private final TextureService service = new TextureService();

    private ExigenceTexture exigence(String optimales, String tolerees) {
        return new ExigenceTexture(
                0, "Test",
                optimales == null ? List.of() : List.of(optimales),
                tolerees == null ? List.of() : List.of(tolerees),
                "TEST", ""
        );
    }

    @Test
    @DisplayName("äwideå → LEGERE+MOYENNE+LOURDE (encodage cassé)")
    void wideEncode() {
        // C'est le cas exact de votre BDD
        String resultat = service.evaluerCompatibiliteTexture(
                "LOURDE",
                List.of(exigence("äwideå", "äwideå"))
        );
        assertEquals("OPTIMALE", resultat,
                "LOURDE matche wide qui inclut LOURDE");
    }

    @Test
    @DisplayName("ämediumlightå → MOYENNE+LEGERE")
    void mediumLight() {
        ExigenceTexture ex = exigence("ämediumlightå", "äheavymediumlightorganicå");

        assertEquals("OPTIMALE", service.evaluerCompatibiliteTexture("MOYENNE", List.of(ex)));
        assertEquals("OPTIMALE", service.evaluerCompatibiliteTexture("LEGERE", List.of(ex)));
        assertEquals("TOLEREE", service.evaluerCompatibiliteTexture("LOURDE", List.of(ex)));
    }

    @Test
    @DisplayName("äheavymediumlightorganicå → tout")
    void heavyAll() {
        ExigenceTexture ex = exigence("äheavymediumlightorganicå", "");
        assertEquals("OPTIMALE", service.evaluerCompatibiliteTexture("LOURDE", List.of(ex)));
        assertEquals("OPTIMALE", service.evaluerCompatibiliteTexture("MOYENNE", List.of(ex)));
        assertEquals("OPTIMALE", service.evaluerCompatibiliteTexture("LEGERE", List.of(ex)));
    }

    @Test
    @DisplayName("Code inconnu → aucune catégorie (mais pas de crash)")
    void codeInconnu() {
        ExigenceTexture ex = exigence("xyzxyz", "");
        assertEquals("INCONNUE",
                service.evaluerCompatibiliteTexture("MOYENNE", List.of(ex)));
    }

    @Test
    @DisplayName("Texture terrain null → INCONNUE")
    void terrainNull() {
        assertEquals("INCONNUE",
                service.evaluerCompatibiliteTexture(null,
                        List.of(exigence("äwideå", ""))));
    }

    @Test
    @DisplayName("Exigences vides → INCONNUE")
    void exigencesVides() {
        assertEquals("INCONNUE",
                service.evaluerCompatibiliteTexture("MOYENNE", List.of()));
        assertEquals("INCONNUE",
                service.evaluerCompatibiliteTexture("MOYENNE", null));
    }
}