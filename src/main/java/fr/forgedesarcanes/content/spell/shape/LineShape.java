package fr.forgedesarcanes.content.spell.shape;

import fr.forgedesarcanes.domain.spell.SpellPoint;
import fr.forgedesarcanes.domain.spell.SpellShape;
import fr.forgedesarcanes.domain.spell.SpellGeometry;
import java.util.List;

public final class LineShape implements SpellShape {
    @Override public String id() { return "line"; }
    @Override public String name() { return "Ligne"; }
    @Override public String description() { return "Tracé dirigé vers la cible."; }
    @Override public String toString() { return name(); }
    @Override public boolean hits(List<SpellPoint> points,double px,double py,double tx,double ty,double ax,double ay) {
        double range=SpellGeometry.lineLength(points);
        double dx=tx-px,dy=ty-py,along=dx*ax+dy*ay,side=Math.abs(dx*ay-dy*ax);
        return along>=0 && along<=Math.max(100,range) && side<=SpellGeometry.LINE_HALF_WIDTH;
    }
}
