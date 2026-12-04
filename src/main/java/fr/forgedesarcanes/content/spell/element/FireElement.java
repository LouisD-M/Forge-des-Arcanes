package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class FireElement implements SpellElement {
    @Override public String id() { return "fire"; }
    @Override public String name() { return "Feu"; }
    @Override public String description() { return "Brûle les ennemis après l’impact."; }
    @Override public String toString() { return name(); }
}
