package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class WindElement implements SpellElement {
    @Override public String id() { return "wind"; }
    @Override public String name() { return "Vent"; }
    @Override public String description() { return "Repousse les ennemis."; }
    @Override public String toString() { return name(); }
}
