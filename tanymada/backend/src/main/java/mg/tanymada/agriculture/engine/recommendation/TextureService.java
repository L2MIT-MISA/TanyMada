
package mg.tanymada.agriculture.engine.recommendation;

import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import mg.tanymada.agriculture.models.catalogue.ExigenceTexture;

public class TextureService {

    public TextureService() {
    }

    /*
     * Convertit une valeur ECOCROP en catégories de texture.
     * Les codes peuvent être concaténés :
     * mediumlight -> MOYENNE + LEGERE
     * heavymediumlightorganic -> LOURDE + MOYENNE
     *                              + LEGERE + ORGANIQUE
     */
    private Set<String> normaliserTextures(String texture) {

        Set<String> categories = new LinkedHashSet<>();

        if (texture == null || texture.isBlank()) {
            return categories;
        }

        String texte = Normalizer.normalize(
                texture.trim().toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "");

        texte = texte.replace("_", "")
                     .replace("-", "")
                     .replace(" ", "");

        // Décomposition des codes ECOCROP concaténés.
        int position = 0;

        while (position < texte.length()) {

            if (texte.startsWith("heavy", position)) {
                categories.add("LOURDE");
                position += 5;
            }
            else if (texte.startsWith("medium", position)) {
                categories.add("MOYENNE");
                position += 6;
            }
            else if (texte.startsWith("light", position)) {
                categories.add("LEGERE");
                position += 5;
            }
            else if (texte.startsWith("organic", position)) {
                categories.add("ORGANIQUE");
                position += 7;
            }
            else if (texte.startsWith("wide", position)) {
                // Préférence large : toutes les textures minérales.
                categories.add("LEGERE");
                categories.add("MOYENNE");
                categories.add("LOURDE");
                position += 4;
            }
            else {
                // Le code n'est pas entièrement interprétable.
                categories.clear();
                break;
            }
        }

        if (!categories.isEmpty()) {
            return categories;
        }

        // Appellations françaises et descriptives.
        switch (texte) {

            case "legere":
            case "sandy":
            case "sand":
            case "sandysoil":
            case "loamysand":
            case "sandyloam":
                categories.add("LEGERE");
                break;

            case "moyenne":
            case "loam":
            case "silt":
            case "siltloam":
            case "clayloam":
            case "siltyclayloam":
                categories.add("MOYENNE");
                break;

            case "lourde":
            case "clay":
            case "siltyclay":
            case "sandyclay":
            case "heavyclay":
                categories.add("LOURDE");
                break;

            case "organique":
                categories.add("ORGANIQUE");
                break;

            default:
                // Valeur inconnue : aucune catégorie inventée.
                break;
        }

        return categories;
    }

    /*
     * Évalue la compatibilité entre la texture du terrain
     * et les exigences ECOCROP d'une culture.
     */
    public String evaluerCompatibiliteTexture(
            String textureTerrain,
            List<ExigenceTexture> exigencesTexture) {

        Set<String> terrain = normaliserTextures(textureTerrain);

        if (terrain.isEmpty()) {
            return "INCONNUE";
        }

        if (exigencesTexture == null || exigencesTexture.isEmpty()) {
            return "INCONNUE";
        }

        Set<String> optimales = new LinkedHashSet<>();
        Set<String> tolerees = new LinkedHashSet<>();

        for (ExigenceTexture profil : exigencesTexture) {

            if (profil == null) {
                continue;
            }

            if (profil.getTexturesOptimales() != null) {

                for (String valeur : profil.getTexturesOptimales()) {
                    optimales.addAll(normaliserTextures(valeur));
                }
            }

            if (profil.getTexturesTolerees() != null) {

                for (String valeur : profil.getTexturesTolerees()) {
                    tolerees.addAll(normaliserTextures(valeur));
                }
            }
        }

        // Aucun code exploitable dans les exigences.
        if (optimales.isEmpty() && tolerees.isEmpty()) {
            return "INCONNUE";
        }

        // Priorité aux exigences optimales.
        for (String categorie : terrain) {
            if (optimales.contains(categorie)) {
                return "OPTIMALE";
            }
        }

        // Ensuite, les exigences tolérées.
        for (String categorie : terrain) {
            if (tolerees.contains(categorie)) {
                return "TOLEREE";
            }
        }

        return "NON_REPERTORIEE";
    }
}
