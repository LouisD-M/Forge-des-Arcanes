package fr.forgedesarcanes.domain.world;

import java.util.List;

public record WorldDefinition(
        String id, String name, String description, String hazardDescription,
        String backgroundHex, List<String> enemyIds, String bossId
) {
    public WorldDefinition {
        if (id == null || id.isBlank() || name == null || name.isBlank() || bossId == null || bossId.isBlank()) {
            throw new IllegalArgumentException("World id, name and boss are required");
        }
        enemyIds = List.copyOf(enemyIds);
    }
    @Override public String toString() { return name; }
}
