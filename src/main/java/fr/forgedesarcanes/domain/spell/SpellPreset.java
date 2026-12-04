package fr.forgedesarcanes.domain.spell;

import java.util.List;

public record SpellPreset(String id, String name, String shapeId, List<String> elementIds) {
    public SpellPreset {
        if (id == null || id.isBlank() || name == null || name.isBlank() || shapeId == null || shapeId.isBlank()) {
            throw new IllegalArgumentException("Preset id, name and shape are required");
        }
        elementIds = List.copyOf(elementIds);
        if (elementIds.isEmpty()) throw new IllegalArgumentException("A spell needs at least one element");
    }
}
