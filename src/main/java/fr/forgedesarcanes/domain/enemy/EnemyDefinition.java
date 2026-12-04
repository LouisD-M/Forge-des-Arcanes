package fr.forgedesarcanes.domain.enemy;

public record EnemyDefinition(
        String id, String name, String description, int maxHealth, double moveSpeed,
        int contactDamage, int xpReward, String colorHex, EnemyRole role, EnemyBrain brain
) {
    public EnemyDefinition {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Enemy id and name are required");
        }
        if (maxHealth <= 0 || moveSpeed < 0 || contactDamage < 0 || xpReward < 0) {
            throw new IllegalArgumentException("Enemy statistics are outside their valid range");
        }
        if (role == null || brain == null) throw new IllegalArgumentException("Enemy role and brain are required");
    }
}
