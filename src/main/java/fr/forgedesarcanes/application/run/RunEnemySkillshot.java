package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.domain.enemy.EnemySkillshotDefinition;
import fr.forgedesarcanes.domain.enemy.EnemySkillshotPattern;

/** Attaque ennemie annoncée avant impact, avec taille et délai figés au lancement. */
public final class RunEnemySkillshot {
    private final EnemySkillshotDefinition definition;
    private final double originX;
    private final double originY;
    private final double targetX;
    private final double targetY;
    private final double aimX;
    private final double aimY;
    private final double sizePixels;
    private final double initialWindupSeconds;
    private double windupRemainingSeconds;
    private double impactFlashRemainingSeconds;
    private boolean impacted;

    public RunEnemySkillshot(EnemySkillshotDefinition definition,
                             double originX, double originY, double targetX, double targetY,
                             double aimX, double aimY, double sizeScale) {
        if (definition == null) throw new IllegalArgumentException("A skillshot definition is required");
        this.definition = definition;
        this.originX = originX;
        this.originY = originY;
        this.targetX = targetX;
        this.targetY = targetY;
        double length = Math.hypot(aimX, aimY);
        this.aimX = length < .001 ? 1 : aimX / length;
        this.aimY = length < .001 ? 0 : aimY / length;
        this.sizePixels = definition.sizePixels() * Math.max(.5, sizeScale);
        this.initialWindupSeconds = definition.baseWindupSeconds() + sizePixels / 300.0;
        this.windupRemainingSeconds = initialWindupSeconds;
    }

    /** Retourne true une seule fois, à la frame où la zone devient dangereuse. */
    public boolean advance(double deltaSeconds) {
        if (!impacted) {
            windupRemainingSeconds -= deltaSeconds;
            if (windupRemainingSeconds <= 0) {
                impacted = true;
                impactFlashRemainingSeconds = .22;
                return true;
            }
            return false;
        }
        impactFlashRemainingSeconds = Math.max(0, impactFlashRemainingSeconds - deltaSeconds);
        return false;
    }

    public boolean finished() { return impacted && impactFlashRemainingSeconds <= 0; }
    public boolean impacted() { return impacted; }
    public double windupRemainingSeconds() { return Math.max(0, windupRemainingSeconds); }
    public double impactFlashRemainingSeconds() { return impactFlashRemainingSeconds; }
    public double sizePixels() { return sizePixels; }
    public double originX() { return originX; }
    public double originY() { return originY; }
    public double targetX() { return targetX; }
    public double targetY() { return targetY; }
    public double aimX() { return aimX; }
    public double aimY() { return aimY; }
    public EnemySkillshotDefinition definition() { return definition; }

    public double telegraphOpacity() {
        if (impacted) return Math.max(0, impactFlashRemainingSeconds / .22);
        double elapsed = initialWindupSeconds - windupRemainingSeconds;
        return .72 + .18 * Math.sin(elapsed * 9);
    }

    public boolean hits(double playerX, double playerY) {
        double dx = playerX - originX;
        double dy = playerY - originY;
        double toward = dx * aimX + dy * aimY;
        double across = Math.abs(dx * aimY - dy * aimX);
        double targetDx = playerX - targetX;
        double targetDy = playerY - targetY;
        double targetDistance = Math.hypot(targetDx, targetDy);
        double width = Math.max(12, sizePixels * .15);

        return switch (definition.pattern()) {
            case LINE -> toward >= 0 && toward <= sizePixels * 3 && across <= width;
            case CIRCLE -> targetDistance <= sizePixels;
            case CONE -> toward >= 0 && toward <= sizePixels * 2.6
                    && across <= Math.max(10, toward * .58);
            case CROSS -> {
                double arm = sizePixels * 1.35;
                double crossWidth = Math.max(12, sizePixels * .16);
                yield (Math.abs(targetDx) <= arm && Math.abs(targetDy) <= crossWidth)
                        || (Math.abs(targetDy) <= arm && Math.abs(targetDx) <= crossWidth);
            }
            case RING -> Math.abs(targetDistance - sizePixels) <= Math.max(10, sizePixels * .16);
            case FAN -> hitsFan(playerX, playerY);
        };
    }

    private boolean hitsFan(double playerX, double playerY) {
        double dx = playerX - originX;
        double dy = playerY - originY;
        double width = Math.max(10, sizePixels * .13);
        for (double offset : new double[]{-.34, 0, .34}) {
            double cos = Math.cos(offset), sin = Math.sin(offset);
            double ax = aimX * cos - aimY * sin;
            double ay = aimX * sin + aimY * cos;
            double along = dx * ax + dy * ay;
            double side = Math.abs(dx * ay - dy * ax);
            if (along >= 0 && along <= sizePixels * 2.8 && side <= width) return true;
        }
        return false;
    }
}
