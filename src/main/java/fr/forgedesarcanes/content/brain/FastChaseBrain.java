package fr.forgedesarcanes.content.brain;

import fr.forgedesarcanes.domain.enemy.EnemyBrain;
import fr.forgedesarcanes.domain.enemy.EnemyIntent;

public final class FastChaseBrain implements EnemyBrain {
    @Override public String id() { return "fast-chase"; }
    @Override public EnemyIntent decide(double ex,double ey,double px,double py,double range) {
        double dx=px-ex, dy=py-ey, d=Math.hypot(dx,dy);
        return new EnemyIntent(d>1?dx/d:0,d>1?dy/d:0,d<=range);
    }
}
