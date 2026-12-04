package fr.forgedesarcanes.content.spell.shape;

import fr.forgedesarcanes.domain.spell.SpellShape;

public final class FreeformShape implements SpellShape {
    @Override public String id() { return "freeform"; }
    @Override public String name() { return "Forme libre"; }
    @Override public String description() { return "Zone dessinée par le joueur."; }
    @Override public String toString() { return name(); }
}
