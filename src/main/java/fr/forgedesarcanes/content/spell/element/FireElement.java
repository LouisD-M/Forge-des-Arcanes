package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class FireElement implements SpellElement {
    @Override public String id() { return "fire"; }
    @Override public String name() { return "Feu"; }
    @Override public String description() { return "Brûle : 4 dégâts/s pendant 2 s."; }

    @Override public void onHit(SpellImpact impact) {
        impact.applyStatus(EnemyStatusType.BURN, 4.0, 2.0);
    }
    @Override public String toString() { return name(); }
}
