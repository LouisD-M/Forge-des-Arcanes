package fr.forgedesarcanes.content.brain;

import fr.forgedesarcanes.domain.enemy.EnemyBrain;
import fr.forgedesarcanes.domain.enemy.EnemyIntent;

public final class RangedBrain implements EnemyBrain {
    @Override public String id() { return "ranged"; }
    @Override public EnemyIntent decide(double ex,double ey,double px,double py,double range) {
        double dx=px-ex, dy=py-ey, d=Math.hypot(dx,dy);
        if(d>210)return new EnemyIntent(dx/d,dy/d,d<300);
        if(d<145)return new EnemyIntent(-dx/d,-dy/d,false);
        return new EnemyIntent(0,0,d<300);
    }
}
