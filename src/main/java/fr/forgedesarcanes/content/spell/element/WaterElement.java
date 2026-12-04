package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class WaterElement implements SpellElement {
    @Override public String id() { return "water"; }
    @Override public String name() { return "Eau"; }
    @Override public String description() { return "Élément bleu à combiner avec les autres."; }
    @Override public String toString() { return name(); }
}
