package fr.forgedesarcanes.domain.spell;

import java.util.List;

public final class SpellConstraints {
    private static final double BASE_SECONDS=0.8;
    private SpellConstraints(){}

    public static double minimumCooldown(String shapeId,List<SpellPoint> points,int elementCount){
        if(elementCount<1)throw new IllegalArgumentException("At least one element is required");
        double extent=points.stream().mapToDouble(p->Math.hypot(p.x()-.5,p.y()-.5)).max().orElse(0);
        double shapeFactor=switch(shapeId){
            case "circle"->1.25;
            case "freeform"->1.15;
            default->1.0;
        };
        double raw=BASE_SECONDS+(elementCount-1)*0.55+extent*1.7*shapeFactor;
        return Math.ceil(raw*2.0)/2.0;
    }
}
