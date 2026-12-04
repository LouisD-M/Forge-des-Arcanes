package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class ArcaneElement implements SpellElement {
    @Override public String id() { return "arcane"; }
    @Override public String name() { return "Arcane"; }
    @Override public String description() { return "Ajoute 18 % de dégâts directs."; }

    @Override public void onHit(SpellImpact impact) {
        impact.bonusDamage(impact.baseDamage() * .18);
    }
    @Override public String toString() { return name(); }
}
