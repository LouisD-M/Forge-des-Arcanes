package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class LightningElement implements SpellElement {
    @Override public String id() { return "lightning"; }
    @Override public String name() { return "Foudre"; }
    @Override public String description() { return "Peut se propager à une cible proche."; }
    @Override public String toString() { return name(); }
}
