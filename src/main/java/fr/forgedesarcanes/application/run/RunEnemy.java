package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.domain.enemy.EnemyDefinition;

public final class RunEnemy {
    private final EnemyDefinition definition;
    private double x;
    private double y;
    private double health;
    private double attackCooldown;

    public RunEnemy(EnemyDefinition definition, double x, double y) {
        this.definition = definition;
        this.x = x;
        this.y = y;
        this.health = definition.role().name().equals("BOSS")
                ? Math.max(180, definition.maxHealth() * 0.18)
                : definition.maxHealth();
    }

    public EnemyDefinition definition() { return definition; }
    public double x() { return x; }
    public double y() { return y; }
    public double health() { return health; }
    public double maxHealth() { return definition.role().name().equals("BOSS")
            ? Math.max(180, definition.maxHealth() * 0.18) : definition.maxHealth(); }
    public double attackCooldown() { return attackCooldown; }

    public void move(double dx, double dy) { x += dx; y += dy; }
    public void damage(double amount) { health -= amount; }
    public void tickCooldown(double delta) { attackCooldown = Math.max(0, attackCooldown - delta); }
    public void resetAttackCooldown() { attackCooldown = definition.role().name().equals("BOSS") ? 1.15 : 1.4; }
}
