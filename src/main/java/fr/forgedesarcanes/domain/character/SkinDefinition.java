package fr.forgedesarcanes.domain.character;

public record SkinDefinition(String id, String name, String characterId, String assetDirectory) {
    public SkinDefinition {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Skin id and name are required");
        }
        if (characterId == null || characterId.isBlank() || assetDirectory == null || assetDirectory.isBlank()) {
            throw new IllegalArgumentException("Skin character and asset directory are required");
        }
    }

    @Override public String toString() { return name; }
}
