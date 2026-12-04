package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class PoisonElement implements SpellElement {
    @Override public String id() { return "poison"; }
    @Override public String name() { return "Poison"; }
    @Override public String description() { return "Empoisonne : 3,5 dégâts/s pendant 3 s."; }

    @Override public void onHit(SpellImpact impact) {
        impact.applyStatus(EnemyStatusType.POISON, 3.5, 3.0);
    }
    @Override public String toString() { return name(); }
}
