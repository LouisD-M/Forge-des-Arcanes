package fr.forgedesarcanes.domain.character;

public record CharacterClassDefinition(
        String id, String name, String description,
        double healthMultiplier, double speedMultiplier, double spellPowerMultiplier
) {
    public CharacterClassDefinition {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Class id and name are required");
        }
        if (healthMultiplier <= 0 || speedMultiplier <= 0 || spellPowerMultiplier <= 0) {
            throw new IllegalArgumentException("Class multipliers must be positive");
        }
    }

    @Override public String toString() { return name; }
}
