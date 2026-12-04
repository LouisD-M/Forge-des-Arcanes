package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class IceElement implements SpellElement {
    @Override public String id() { return "ice"; }
    @Override public String name() { return "Glace"; }
    @Override public String description() { return "Ralentit la cible de 45 % pendant 2 s."; }

    @Override public void onHit(SpellImpact impact) {
        impact.applyStatus(EnemyStatusType.SLOW, .45, 2.0);
    }
    @Override public String toString() { return name(); }
}
