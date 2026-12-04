package fr.forgedesarcanes.domain.spell;

import java.util.List;

public interface SpellShape {
    String id();
    String name();
    String description();

    boolean hits(List<SpellPoint> points, double playerX, double playerY,
                 double targetX, double targetY, double aimX, double aimY);
}
