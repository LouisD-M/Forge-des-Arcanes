package fr.forgedesarcanes.domain.spell;

public record SpellPoint(double x,double y){
    public SpellPoint{
        if(x<0||x>1||y<0||y>1)throw new IllegalArgumentException("Coordinates must be normalized between 0 and 1");
    }
}
