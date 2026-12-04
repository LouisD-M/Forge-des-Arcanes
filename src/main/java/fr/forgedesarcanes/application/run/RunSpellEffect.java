package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.domain.spell.SpellBehavior;
import fr.forgedesarcanes.domain.spell.SpellGeometry;
import fr.forgedesarcanes.domain.spell.SpellPreset;
import fr.forgedesarcanes.domain.spell.SpellShape;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** État d'un sort lancé : mouvement, durée, zones de collision et cadence des impacts. */
public final class RunSpellEffect {
    private static final double PROJECTILE_SPEED = 520;
    private static final double ORBIT_HIT_INTERVAL = .34;

    private final SpellPreset preset;
    private final SpellShape shape;
    private final double startX;
    private final double startY;
    private final double directionX;
    private final double directionY;
    private final double travelDistance;
    private final double totalDamage;
    private final Set<RunEnemy> hitOnce = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Map<RunEnemy, Double> targetCooldowns = new IdentityHashMap<>();

    private double originX;
    private double originY;
    private double aimX;
    private double aimY;
    private double remainingSeconds;
    private double elapsedSeconds;
    private double pulseTimer;

    public RunSpellEffect(SpellPreset preset, SpellShape shape,
                          double playerX, double playerY, double targetX, double targetY,
                          double arenaWidth, double arenaHeight, double totalDamage) {
        if (preset == null || shape == null) throw new IllegalArgumentException("Spell data is required");
        this.preset = preset;
        this.shape = shape;
        this.startX = playerX;
        this.startY = playerY;
        double dx = targetX - playerX;
        double dy = targetY - playerY;
        double distance = Math.hypot(dx, dy);
        this.directionX = distance < .001 ? 1 : dx / distance;
        this.directionY = distance < .001 ? 0 : dy / distance;
        this.aimX = directionX;
        this.aimY = directionY;
        this.originX = preset.behavior() == SpellBehavior.PULSING_ZONE ? targetX : playerX;
        this.originY = preset.behavior() == SpellBehavior.PULSING_ZONE ? targetY : playerY;
        this.totalDamage = totalDamage;
        this.travelDistance = distanceToArenaEdge(playerX, playerY, directionX, directionY, arenaWidth, arenaHeight)
                + shapeReach(preset);
        this.remainingSeconds = preset.behavior() == SpellBehavior.TRAVERSING
                ? (travelDistance / PROJECTILE_SPEED) : preset.behavior().durationSeconds();
    }

    /** Fait avancer l'effet et retourne les ennemis touchés pendant cette frame. */
    public List<RunEnemy> advance(double dt, double playerX, double playerY, List<RunEnemy> enemies) {
        if (finished() || dt <= 0) return List.of();
        elapsedSeconds += dt;
        remainingSeconds = Math.max(0, remainingSeconds - dt);
        targetCooldowns.replaceAll((enemy, seconds) -> seconds - dt);
        targetCooldowns.values().removeIf(seconds -> seconds <= 0);

        SpellBehavior behavior = preset.behavior();
        boolean pulse = behavior == SpellBehavior.TRAVERSING;
        if (behavior == SpellBehavior.TRAVERSING) {
            double progress = Math.min(travelDistance, elapsedSeconds * PROJECTILE_SPEED);
            originX = startX + directionX * progress;
            originY = startY + directionY * progress;
        } else if (behavior == SpellBehavior.ORBIT) {
            pulseTimer -= dt;
            if (pulseTimer > 0) return List.of();
            pulseTimer += .10;
            originX = playerX;
            originY = playerY;
            double angle = Math.atan2(directionY, directionX) + elapsedSeconds * 5.2;
            aimX = Math.cos(angle);
            aimY = Math.sin(angle);
            pulse = true;
        } else {
            pulseTimer -= dt;
            if (pulseTimer > 0) return List.of();
            pulseTimer += behavior.pulseIntervalSeconds();
            pulse = true;
        }
        if (!pulse) return List.of();

        List<RunEnemy> hits = new ArrayList<>();
        for (RunEnemy enemy : enemies) {
            if (enemy.health() <= 0) continue;
            if (behavior == SpellBehavior.TRAVERSING) {
                if (hitOnce.contains(enemy)) continue;
            } else if (targetCooldowns.containsKey(enemy)) {
                continue;
            }
            if (!hits(enemy.x(), enemy.y())) continue;
            hits.add(enemy);
            if (behavior == SpellBehavior.TRAVERSING) hitOnce.add(enemy);
            else targetCooldowns.put(enemy, ORBIT_HIT_INTERVAL);
        }
        return hits;
    }

    private boolean hits(double targetX, double targetY) {
        if (preset.behavior() == SpellBehavior.ORBIT && preset.shapeId().equals("circle")) {
            double radius = SpellGeometry.circleRadius(preset.points());
            return Math.abs(Math.hypot(targetX - originX, targetY - originY) - radius) <= 28;
        }
        return shape.hits(preset.points(), originX, originY, targetX, targetY, aimX, aimY);
    }

    private static double distanceToArenaEdge(double x, double y, double dx, double dy,
                                               double width, double height) {
        double distance = Double.POSITIVE_INFINITY;
        if (dx > .0001) distance = Math.min(distance, (width - 22 - x) / dx);
        else if (dx < -.0001) distance = Math.min(distance, (22 - x) / dx);
        if (dy > .0001) distance = Math.min(distance, (height - 46 - y) / dy);
        else if (dy < -.0001) distance = Math.min(distance, (62 - y) / dy);
        return Double.isFinite(distance) && distance > 0 ? distance : Math.max(width, height);
    }

    private static double shapeReach(SpellPreset preset) {
        return switch (preset.shapeId()) {
            case "line" -> SpellGeometry.lineLength(preset.points());
            case "circle" -> SpellGeometry.circleRadius(preset.points());
            case "freeform" -> SpellGeometry.freeformReach(preset.points());
            default -> 100;
        };
    }

    public SpellPreset preset() { return preset; }
    public double originX() { return originX; }
    public double originY() { return originY; }
    public double aimX() { return aimX; }
    public double aimY() { return aimY; }
    public double remainingSeconds() { return remainingSeconds; }
    public double durationSeconds() {
        return preset.behavior() == SpellBehavior.TRAVERSING
                ? travelDistance / PROJECTILE_SPEED : preset.behavior().durationSeconds();
    }
    public double phase() { return elapsedSeconds; }
    public double damagePerHit() {
        return preset.behavior() == SpellBehavior.TRAVERSING
                ? totalDamage : totalDamage * preset.behavior().damageMultiplier();
    }
    public double opacity() {
        if (preset.behavior() == SpellBehavior.PULSING_ZONE) {
            return .68 + .32 * Math.sin(elapsedSeconds * Math.PI * 2 / preset.behavior().pulseIntervalSeconds());
        }
        return durationSeconds() <= 0 ? 0 : Math.max(0, remainingSeconds / durationSeconds());
    }
    public boolean finished() { return remainingSeconds <= 0; }
}
