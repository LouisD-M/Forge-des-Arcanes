package fr.forgedesarcanes.content.spell.shape;

import fr.forgedesarcanes.domain.spell.SpellPoint;
import fr.forgedesarcanes.domain.spell.SpellShape;
import java.util.List;

public final class LineShape implements SpellShape {
    @Override public String id() { return "line"; }
    @Override public String name() { return "Ligne"; }
    @Override public String description() { return "Tracé dirigé vers la cible."; }
    @Override public String toString() { return name(); }
    @Override public boolean hits(List<SpellPoint> points,double px,double py,double tx,double ty,double ax,double ay) {
        double range=points.stream().mapToDouble(p->Math.hypot(p.x()-.5,p.y()-.5)).max().orElse(.22)*620;
        double dx=tx-px,dy=ty-py,along=dx*ax+dy*ay,side=Math.abs(dx*ay-dy*ax);
        return along>=0 && along<=Math.max(100,range) && side<=34;
    }
}
