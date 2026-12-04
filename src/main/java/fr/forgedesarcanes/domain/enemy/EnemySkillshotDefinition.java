package fr.forgedesarcanes.domain.enemy;

public record EnemySkillshotDefinition(
        String id,
        String name,
        EnemySkillshotPattern pattern,
        String elementId,
        String colorHex,
        double sizePixels,
        double damage,
        double baseWindupSeconds,
        double cooldownSeconds
) {
    public EnemySkillshotDefinition {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Skillshot id and name are required");
        }
        if (pattern == null || elementId == null || colorHex == null) {
            throw new IllegalArgumentException("Skillshot visuals are required");
        }
        if (sizePixels <= 0 || damage < 0 || baseWindupSeconds <= 0 || cooldownSeconds <= 0) {
            throw new IllegalArgumentException("Skillshot values must be positive");
        }
    }
}
