package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class WindElement implements SpellElement {
    @Override public String id() { return "wind"; }
    @Override public String name() { return "Vent"; }
    @Override public String description() { return "Repousse la cible de 55 pixels."; }

    @Override public void onHit(SpellImpact impact) {
        impact.knockback(55);
    }
    @Override public String toString() { return name(); }
}
