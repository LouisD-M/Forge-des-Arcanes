package fr.forgedesarcanes.domain.character;

public record CharacterDefinition(String id, String name, String description, String defaultSkinId) {
    public CharacterDefinition {
        require(id, "id");
        require(name, "name");
        require(defaultSkinId, "defaultSkinId");
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
    }

    @Override public String toString() { return name; }
}
