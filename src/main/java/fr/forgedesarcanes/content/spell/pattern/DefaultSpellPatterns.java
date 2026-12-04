package fr.forgedesarcanes.content.spell.pattern;

import fr.forgedesarcanes.domain.spell.SpellPattern;
import fr.forgedesarcanes.domain.spell.SpellPoint;

import java.util.ArrayList;
import java.util.List;

/** Modèles dessinés fournis comme point de départ, jamais imposés au joueur. */
public final class DefaultSpellPatterns {
    private static final List<SpellPattern> PATTERNS = List.of(
            new SpellPattern("straight-line", "Trait droit", "line",
                    points(.5, .5, .96, .5)),
            new SpellPattern("wide-circle", "Cercle large", "circle",
                    points(.5, .5, .96, .5)),
            new SpellPattern("cone", "Cône", "freeform", cone()),
            new SpellPattern("cross", "Croix", "freeform", points(
                    .42,.05, .58,.05, .58,.42, .95,.42, .95,.58, .58,.58,
                    .58,.95, .42,.95, .42,.58, .05,.58, .05,.42, .42,.42)),
            new SpellPattern("star", "Étoile", "freeform", star()),
            new SpellPattern("lightning-bolt", "Éclair", "freeform", points(
                    .54,.05, .82,.05, .64,.40, .85,.40, .28,.95, .44,.58, .22,.58)),
            new SpellPattern("octagon", "Octogone", "freeform", regularPolygon(8))
    );

    private DefaultSpellPatterns() {}

    public static List<SpellPattern> all() { return PATTERNS; }

    private static List<SpellPoint> cone() {
        List<SpellPoint> points = new ArrayList<>();
        points.add(point(.5, .5));
        for (int step = 0; step <= 10; step++) {
            double angle = Math.toRadians(-58 + step * 11.6);
            points.add(point(.5 + Math.cos(angle) * .46, .5 + Math.sin(angle) * .46));
        }
        return List.copyOf(points);
    }

    private static List<SpellPoint> star() {
        List<SpellPoint> points = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            double radius = i % 2 == 0 ? .46 : .20;
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            points.add(point(.5 + Math.cos(angle) * radius, .5 + Math.sin(angle) * radius));
        }
        return List.copyOf(points);
    }

    private static List<SpellPoint> regularPolygon(int sides) {
        List<SpellPoint> points = new ArrayList<>();
        for (int i = 0; i < sides; i++) {
            double angle = -Math.PI / 2 + i * Math.PI * 2 / sides;
            points.add(point(.5 + Math.cos(angle) * .46, .5 + Math.sin(angle) * .46));
        }
        return List.copyOf(points);
    }

    private static List<SpellPoint> points(double... coordinates) {
        List<SpellPoint> points = new ArrayList<>();
        for (int i = 0; i < coordinates.length; i += 2) {
            points.add(point(coordinates[i], coordinates[i + 1]));
        }
        return List.copyOf(points);
    }

    private static SpellPoint point(double x, double y) { return new SpellPoint(x, y); }
}
