package mg.tanymada.agriculture.engine.recommendation;

import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import mg.tanymada.agriculture.models.catalogue.ExigenceTexture;

public class TextureService {

    /*
     * Normalise une appellation de texture.
     */
    private String normaliserTexture(String texture) {

        if (texture == null) {
            return null;
        }

        String texte = texture.trim().toLowerCase(Locale.ROOT);

        // Supprimer les accents.
        texte = Normalizer.normalize(texte, Normalizer.Form.NFD);

        texte = texte.replaceAll("\\p{M}", "");

        // Harmoniser les appellations.
        if (texte.equals("light") || texte.equals("light soil")
                || texte.equals("legere")) {
            return "legere";
        }

        if (texte.equals("medium") || texte.equals("medium soil")
                || texte.equals("moyenne")) {
            return "moyenne";
        }

        if (texte.equals("heavy") || texte.equals("heavy soil")
                || texte.equals("lourde")) {
            return "lourde";
        }

        if (texte.equals("organic") || texte.equals("organic soil")
                || texte.equals("organique")) {
            return "organique";
        }

        return texte;
    }


    /*
     * Évalue la compatibilité entre la texture du terrain
     * et les textures référencées pour une culture.
     */
    public String evaluerCompatibiliteTexture(
            String textureTerrain,
            List<ExigenceTexture> exigencesTexture) {

        if (textureTerrain == null) {
            return "INCONNUE";
        }

        String texture = normaliserTexture(textureTerrain);

        if (texture == null || texture.isEmpty()) {
            return "INCONNUE";
        }

        Set<String> texturesOptimales = new LinkedHashSet<>();
        Set<String> texturesTolerees = new LinkedHashSet<>();

        if (exigencesTexture == null) {
            return "INCONNUE";
        }

        // Parcourir les profils de texture.
        for (ExigenceTexture profil : exigencesTexture) {

            if (profil == null) {
                continue;
            }

            // Récupérer les textures optimales.
            if (profil.getTexturesOptimales() != null) {

                for (String valeur : profil.getTexturesOptimales()) {

                    if (valeur != null) {
                        texturesOptimales.add(
                                normaliserTexture(valeur)
                        );
                    }
                }
            }

            // Récupérer les textures tolérées.
            if (profil.getTexturesTolerees() != null) {

                for (String valeur : profil.getTexturesTolerees()) {

                    if (valeur != null) {
                        texturesTolerees.add(
                                normaliserTexture(valeur)
                        );
                    }
                }
            }
        }

        // Comparer la texture du terrain aux exigences.
        if (texturesOptimales.contains(texture)) {
            return "OPTIMALE";
        }

        if (texturesTolerees.contains(texture)) {
            return "TOLEREE";
        }

        if (texturesOptimales.isEmpty() && texturesTolerees.isEmpty()) {
            return "INCONNUE";
        }

        return "NON_REPERTORIEE";
    }
}