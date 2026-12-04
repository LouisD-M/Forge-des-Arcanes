package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class LightningElement implements SpellElement {
    @Override public String id() { return "lightning"; }
    @Override public String name() { return "Foudre"; }
    @Override public String description() { return "L'éclair rebondit une fois sur un ennemi proche."; }

    @Override public void onHit(SpellImpact impact) {
        impact.chainDamage(impact.baseDamage() * .3, 1, 125);
    }
    @Override public String toString() { return name(); }
}
