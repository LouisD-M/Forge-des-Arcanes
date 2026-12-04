package fr.forgedesarcanes.domain.spell;

import java.util.List;

/** Dimensions communes au calcul des impacts, à l'aperçu et au rendu en jeu. */
public final class SpellGeometry {
    public static final double LINE_HALF_WIDTH = 34;
    public static final double FREEFORM_SCALE = 500;

    private SpellGeometry() {}

    public static double maxDrawExtent(List<SpellPoint> points) {
        return points.stream().mapToDouble(point -> Math.hypot(point.x() - .5, point.y() - .5))
                .max().orElse(0);
    }

    public static double lineLength(List<SpellPoint> points) {
        return Math.max(100, maxDrawExtent(points) * 620);
    }

    public static double circleRadius(List<SpellPoint> points) {
        return Math.max(70, maxDrawExtent(points) * 520);
    }

    public static double freeformReach(List<SpellPoint> points) {
        return maxDrawExtent(points) * FREEFORM_SCALE;
    }

    public static String sizeLabel(String shapeId, List<SpellPoint> points) {
        return switch (shapeId) {
            case "line" -> String.format("Ligne %d × %d px",
                    Math.round(lineLength(points)), Math.round(LINE_HALF_WIDTH * 2));
            case "circle" -> String.format("Cercle Ø %d px", Math.round(circleRadius(points) * 2));
            case "freeform" -> String.format("Forme ~ Ø %d px",
                    Math.round(freeformReach(points) * 2));
            default -> "Zone standard";
        };
    }
}
