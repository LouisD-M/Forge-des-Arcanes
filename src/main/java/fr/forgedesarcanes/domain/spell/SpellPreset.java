package fr.forgedesarcanes.domain.spell;

import java.util.List;

public record SpellPreset(
        String id, String name, String shapeId, List<String> elementIds,
        List<SpellPoint> points, double cooldownSeconds, SpellBehavior behavior
) {
    public SpellPreset {
        if (id == null || id.isBlank() || name == null || name.isBlank()
                || shapeId == null || shapeId.isBlank()) {
            throw new IllegalArgumentException("Preset id, name and shape are required");
        }
        if (behavior == null) throw new IllegalArgumentException("A spell behavior is required");
        elementIds = List.copyOf(elementIds);
        points = List.copyOf(points);
        if (elementIds.isEmpty()) throw new IllegalArgumentException("A spell needs at least one element");
        if (points.size() < 2) throw new IllegalArgumentException("Draw at least two points");
        double minimum = SpellConstraints.minimumCooldown(shapeId, points, elementIds.size());
        if (cooldownSeconds < minimum) {
            throw new IllegalArgumentException("Cooldown is below the spell complexity minimum");
        }
        if (cooldownSeconds > 20) throw new IllegalArgumentException("Cooldown cannot exceed 20 seconds");
    }

    /** Compatibilité avec les anciens appels : le comportement dépend de la forme choisie. */
    public SpellPreset(String id, String name, String shapeId, List<String> elementIds,
                       List<SpellPoint> points, double cooldownSeconds) {
        this(id, name, shapeId, elementIds, points, cooldownSeconds, SpellBehavior.defaultForShape(shapeId));
    }

    @Override public String toString() {
        return name + " • " + shapeId + " • " + behavior.label() + " • "
                + String.format("%.1f s", cooldownSeconds);
    }
}
