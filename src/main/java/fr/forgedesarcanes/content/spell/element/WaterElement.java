package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class WaterElement implements SpellElement {
    @Override public String id() { return "water"; }
    @Override public String name() { return "Eau"; }
    @Override public String description() { return "Trempe la cible et prépare la synergie Marée conductrice."; }

    @Override public void onHit(SpellImpact impact) {
        impact.applyStatus(EnemyStatusType.SOAKED, 0, 2.5);
    }
    @Override public String toString() { return name(); }
}
