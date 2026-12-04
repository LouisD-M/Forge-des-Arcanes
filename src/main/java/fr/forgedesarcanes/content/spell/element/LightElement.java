package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class LightElement implements SpellElement {
    @Override public String id() { return "light"; }
    @Override public String name() { return "Lumière"; }
    @Override public String description() { return "Marque la cible : elle subit 25 % de dégâts en plus pendant 3 s."; }

    @Override public void onHit(SpellImpact impact) {
        impact.applyStatus(EnemyStatusType.MARKED, .25, 3.0);
    }
    @Override public String toString() { return name(); }
}
