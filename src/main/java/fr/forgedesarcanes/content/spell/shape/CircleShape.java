package fr.forgedesarcanes.content.spell.shape;

import fr.forgedesarcanes.domain.spell.SpellShape;

public final class CircleShape implements SpellShape {
    @Override public String id() { return "circle"; }
    @Override public String name() { return "Cercle"; }
    @Override public String description() { return "Zone centrée autour du joueur ou de la cible."; }
    @Override public String toString() { return name(); }
}
