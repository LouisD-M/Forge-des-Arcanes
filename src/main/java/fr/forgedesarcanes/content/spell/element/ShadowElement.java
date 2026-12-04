package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class ShadowElement implements SpellElement {
    @Override public String id() { return "shadow"; }
    @Override public String name() { return "Ombre"; }
    @Override public String description() { return "Élément indigo à combiner avec les autres."; }
    @Override public String toString() { return name(); }
}
