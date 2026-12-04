package fr.forgedesarcanes.content.spell.shape;

import fr.forgedesarcanes.domain.spell.SpellShape;

public final class LineShape implements SpellShape {
    @Override public String id() { return "line"; }
    @Override public String name() { return "Ligne"; }
    @Override public String description() { return "Tracé dirigé vers la cible."; }
    @Override public String toString() { return name(); }
}
