package fr.forgedesarcanes.content.spell.shape;

import fr.forgedesarcanes.domain.spell.SpellPoint;
import fr.forgedesarcanes.domain.spell.SpellShape;
import java.util.List;

public final class CircleShape implements SpellShape {
    @Override public String id() { return "circle"; }
    @Override public String name() { return "Cercle"; }
    @Override public String description() { return "Zone circulaire centrée sur le joueur."; }
    @Override public String toString() { return name(); }
    @Override public boolean hits(List<SpellPoint> points,double px,double py,double tx,double ty,double ax,double ay) {
        double radius=points.stream().mapToDouble(p->Math.hypot(p.x()-.5,p.y()-.5)).max().orElse(.18)*520;
        return Math.hypot(tx-px,ty-py)<=Math.max(70,radius);
    }
}
