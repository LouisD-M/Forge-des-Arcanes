package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class ArcaneElement implements SpellElement {
    @Override public String id() { return "arcane"; }
    @Override public String name() { return "Arcane"; }
    @Override public String description() { return "Élément rose à combiner avec les autres."; }
    @Override public String toString() { return name(); }
}
