package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.domain.enemy.EnemyDefinition;
import fr.forgedesarcanes.domain.enemy.EnemyRole;
import fr.forgedesarcanes.domain.enemy.EnemyStatusType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public final class RunEnemy {
    private final EnemyDefinition definition;
    private double x;
    private double y;
    private double health;
    private double attackCooldown;
    private double attackVisualTimer;
    private final Map<EnemyStatusType, TimedStatus> statuses = new EnumMap<>(EnemyStatusType.class);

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
    public Set<EnemyStatusType> statuses() { return Set.copyOf(statuses.keySet()); }
    public boolean hasStatus(EnemyStatusType type) { return statuses.containsKey(type); }
    public double statusMagnitude(EnemyStatusType type) {
        TimedStatus status = statuses.get(type);
        return status == null ? 0 : status.magnitude;
    }

    public void applyStatus(EnemyStatusType type, double magnitude, double durationSeconds) {
        if (durationSeconds <= 0) return;
        TimedStatus current = statuses.get(type);
        if (current == null) statuses.put(type, new TimedStatus(magnitude, durationSeconds));
        else {
            current.magnitude = Math.max(current.magnitude, magnitude);
            current.remainingSeconds = Math.max(current.remainingSeconds, durationSeconds);
        }
    }

    public void consumeStatus(EnemyStatusType type) { statuses.remove(type); }

    public void tickStatuses(double delta) {
        var iterator = statuses.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            TimedStatus status = entry.getValue();
            double activeTime = Math.min(delta, status.remainingSeconds);
            if (entry.getKey() == EnemyStatusType.BURN || entry.getKey() == EnemyStatusType.POISON) {
                health -= status.magnitude * activeTime;
            }
            status.remainingSeconds -= delta;
            if (status.remainingSeconds <= 0) iterator.remove();
        }
    }

    public double movementMultiplier() {
        if (hasStatus(EnemyStatusType.STUN)) return 0;
        return Math.max(.25, 1 - statusMagnitude(EnemyStatusType.SLOW));
    }

    /** Rayon affiché et utilisé pour détecter le vrai contact avec le joueur. */
    public double collisionRadius() {
        return switch (definition.role()) {
            case BOSS -> 26;
            case ELITE -> 16;
            default -> 12;
        };
    }

    public void move(double dx, double dy) { x += dx; y += dy; }
    public void damage(double amount) {
        double multiplier = 1 + statusMagnitude(EnemyStatusType.MARKED);
        health -= amount * multiplier;
    }
    public void tickCooldown(double delta) { attackCooldown = Math.max(0, attackCooldown - delta); }
    public void showAttackVisual() { attackVisualTimer = .24; }
    public void tickAttackVisual(double delta) { attackVisualTimer = Math.max(0, attackVisualTimer - delta); }
    public void resetAttackCooldown() { attackCooldown = definition.role() == EnemyRole.BOSS ? 1.15 : 1.4; }
    public void resetAttackCooldown(double seconds) { attackCooldown = Math.max(.25, seconds); }

    private static final class TimedStatus {
        private double magnitude;
        private double remainingSeconds;
        private TimedStatus(double magnitude, double remainingSeconds) {
            this.magnitude = magnitude;
            this.remainingSeconds = remainingSeconds;
        }
    }
}
