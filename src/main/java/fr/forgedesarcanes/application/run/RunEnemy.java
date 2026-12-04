package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.domain.enemy.EnemyDefinition;
import fr.forgedesarcanes.domain.enemy.EnemyRole;

public final class RunEnemy {
    private final EnemyDefinition definition;
    private double x;
    private double y;
    private double health;
    private double attackCooldown;
    private double attackVisualTimer;

    public RunEnemy(EnemyDefinition definition, double x, double y) {
        this.definition = definition;
        this.x = x;
        this.y = y;
        this.health = definition.role() == EnemyRole.BOSS
                ? Math.max(180, definition.maxHealth() * 0.18)
                : definition.maxHealth();
    }

    public EnemyDefinition definition() { return definition; }
    public double x() { return x; }
    public double y() { return y; }
    public double health() { return health; }
    public double maxHealth() { return definition.role() == EnemyRole.BOSS
            ? Math.max(180, definition.maxHealth() * 0.18) : definition.maxHealth(); }
    public double attackCooldown() { return attackCooldown; }
    public double attackVisualTimer() { return attackVisualTimer; }

    /** Rayon affiché et utilisé pour détecter le vrai contact avec le joueur. */
    public double collisionRadius() {
        return switch (definition.role()) {
            case BOSS -> 26;
            case ELITE -> 16;
            default -> 12;
        };
    }

    public void move(double dx, double dy) { x += dx; y += dy; }
    public void damage(double amount) { health -= amount; }
    public void tickCooldown(double delta) { attackCooldown = Math.max(0, attackCooldown - delta); }
    public void showAttackVisual() { attackVisualTimer = .24; }
    public void tickAttackVisual(double delta) { attackVisualTimer = Math.max(0, attackVisualTimer - delta); }
    public void resetAttackCooldown() { attackCooldown = definition.role() == EnemyRole.BOSS ? 1.15 : 1.4; }
}
