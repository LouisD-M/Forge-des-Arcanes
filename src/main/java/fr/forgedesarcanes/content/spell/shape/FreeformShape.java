package fr.forgedesarcanes.content.spell.shape;

import fr.forgedesarcanes.domain.spell.SpellPoint;
import fr.forgedesarcanes.domain.spell.SpellShape;
import fr.forgedesarcanes.domain.spell.SpellGeometry;
import java.util.List;

public final class FreeformShape implements SpellShape {
    @Override public String id() { return "freeform"; }
    @Override public String name() { return "Forme libre"; }
    @Override public String description() { return "Zone définie par le tracé du joueur."; }
    @Override public String toString() { return name(); }
    @Override public boolean hits(List<SpellPoint> points,double px,double py,double tx,double ty,double ax,double ay) {
        if(points.size()<3)return false;
        double dx=tx-px,dy=ty-py;
        double lx=(dx*ax+dy*ay)/SpellGeometry.FREEFORM_SCALE+.5;
        double ly=(-dx*ay+dy*ax)/SpellGeometry.FREEFORM_SCALE+.5;
        boolean inside=false;
        for(int i=0,j=points.size()-1;i<points.size();j=i++){
            SpellPoint a=points.get(i),b=points.get(j);
            if(((a.y()>ly)!=(b.y()>ly)) && lx<(b.x()-a.x())*(ly-a.y())/(b.y()-a.y())+a.x()) inside=!inside;
        }
        return inside;
    }
}
