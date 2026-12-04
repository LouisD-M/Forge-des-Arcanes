package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class LightElement implements SpellElement {
    @Override public String id() { return "light"; }
    @Override public String name() { return "Lumière"; }
    @Override public String description() { return "Élément or pâle à combiner avec les autres."; }
    @Override public String toString() { return name(); }
}
