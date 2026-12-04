package fr.forgedesarcanes.ui.render;

import java.awt.Color;

/** Couleurs de lecture rapide des éléments dans l'arène. */
public final class SpellElementPalette {
    private static final Color FALLBACK = new Color(255, 90, 190);

    private SpellElementPalette() {}

    public static Color colorFor(String elementId) {
        return switch (elementId) {
            case "fire" -> new Color(255, 222, 55);       // Feu : jaune
            case "ice" -> new Color(242, 250, 255);       // Glace : blanc
            case "lightning" -> new Color(185, 105, 255); // Éclair : violet
            case "wind" -> new Color(64, 225, 210);       // Vent : turquoise
            case "water" -> new Color(65, 165, 255);       // Eau : bleu
            case "earth" -> new Color(190, 133, 87);       // Terre : ocre
            case "poison" -> new Color(164, 232, 71);      // Poison : vert acide
            case "shadow" -> new Color(128, 104, 220);     // Ombre : indigo
            case "arcane" -> new Color(255, 104, 203);     // Arcane : rose
            case "light" -> new Color(255, 242, 166);      // Lumière : or pâle
            default -> FALLBACK;
        };
    }
}
