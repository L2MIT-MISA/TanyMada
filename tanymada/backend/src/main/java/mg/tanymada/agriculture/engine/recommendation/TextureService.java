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

    /**
     * Normalise une valeur ECOCROP en catégories de texture.
     * <p>
     * Gère :
     * <ul>
     *   <li>codes concaténés (mediumlight, heavymediumlightorganic)</li>
     *   <li>caractères parasites (ä, å, Ä, Å, quotes, espaces)</li>
     *   <li>appellations françaises et anglaises</li>
     * </ul>
     * <p>
     * Ne vide JAMAIS les catégories déjà extraites en cas de code inconnu.
     */
    private Set<String> normaliserTextures(String texture) {

        Set<String> categories = new LinkedHashSet<>();

        if (texture == null || texture.isBlank()) {
            return categories;
        }

        // 1. Retirer les artefacts d'encodage cassé AVANT la normalisation NFD.
        //    (ä, å, Ä, Å, quotes). Ces caractères ne sont jamais présents
        //    dans un code Ecocrop légitime.
        String texte = texture
                .replaceAll("[äåÄÅ\"']", "")
                .trim()
                .toLowerCase(Locale.ROOT);

        // 2. Normalisation Unicode (accents résiduels).
        texte = Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        // 3. Retirer les séparateurs (underscore, tiret, espace).
        texte = texte.replaceAll("[^a-z0-9]", "");

        if (texte.isEmpty()) {
            return categories;
        }

        // 4. Décomposition gloutonne des codes ECOCROP concaténés.
        int position = 0;
        boolean codeReconnu = false;

        while (position < texte.length()) {

            if (texte.startsWith("heavy", position)) {
                categories.add("LOURDE");
                position += 5;
                codeReconnu = true;
            }
            else if (texte.startsWith("medium", position)) {
                categories.add("MOYENNE");
                position += 6;
                codeReconnu = true;
            }
            else if (texte.startsWith("light", position)) {
                categories.add("LEGERE");
                position += 5;
                codeReconnu = true;
            }
            else if (texte.startsWith("organic", position)) {
                categories.add("ORGANIQUE");
                position += 7;
                codeReconnu = true;
            }
            else if (texte.startsWith("wide", position)) {
                categories.add("LEGERE");
                categories.add("MOYENNE");
                categories.add("LOURDE");
                position += 4;
                codeReconnu = true;
            }
            else {
                System.err.println(
                    "[TextureService] Code ECOCROP non reconnu à la position "
                    + position + " dans : " + texte
                );
                break;
            }
        }

        if (codeReconnu) {
            return categories;
        }

        // 5. Fallback : appellations françaises et descriptives.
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
                System.err.println(
                    "[TextureService] Texture non reconnue : " + texture
                );
                break;
        }

        return categories;
    }

    /**
     * Évalue la compatibilité texture terrain / exigences culture.
     *
     * @return OPTIMALE, TOLEREE, NON_REPERTORIEE, INCONNUE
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

        if (optimales.isEmpty() && tolerees.isEmpty()) {
            return "INCONNUE";
        }

        for (String categorie : terrain) {
            if (optimales.contains(categorie)) {
                return "OPTIMALE";
            }
        }

        for (String categorie : terrain) {
            if (tolerees.contains(categorie)) {
                return "TOLEREE";
            }
        }

        return "NON_REPERTORIEE";
    }
}