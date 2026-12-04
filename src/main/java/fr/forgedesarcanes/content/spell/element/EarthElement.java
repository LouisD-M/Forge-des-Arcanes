package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class EarthElement implements SpellElement {
    @Override public String id() { return "earth"; }
    @Override public String name() { return "Terre"; }
    @Override public String description() { return "Élément ocre à combiner avec les autres."; }
    @Override public String toString() { return name(); }
}
