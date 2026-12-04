package fr.forgedesarcanes.domain.spell;

import java.util.List;

/** Tracé de départ que le joueur peut charger puis personnaliser dans l'atelier. */
public record SpellPattern(String id, String name, String shapeId, List<SpellPoint> points) {
    public SpellPattern {
        if (id == null || id.isBlank() || name == null || name.isBlank()
                || shapeId == null || shapeId.isBlank()) {
            throw new IllegalArgumentException("Pattern id, name and shape are required");
        }
        points = List.copyOf(points);
        if (points.size() < 2) throw new IllegalArgumentException("A pattern needs at least two points");
    }

    @Override public String toString() { return name; }
}
