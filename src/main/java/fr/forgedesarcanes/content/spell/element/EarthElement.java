package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class EarthElement implements SpellElement {
    @Override public String id() { return "earth"; }
    @Override public String name() { return "Terre"; }
    @Override public String description() { return "Étourdit brièvement la cible."; }

    @Override public void onHit(SpellImpact impact) {
        impact.applyStatus(EnemyStatusType.STUN, 0, .35);
    }
    @Override public String toString() { return name(); }
}
