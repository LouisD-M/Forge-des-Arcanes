package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class PoisonElement implements SpellElement {
    @Override public String id() { return "poison"; }
    @Override public String name() { return "Poison"; }
    @Override public String description() { return "Élément vert acide à combiner avec les autres."; }
    @Override public String toString() { return name(); }
}
