package fr.forgedesarcanes.content.spell.combo;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellCombo;
import fr.forgedesarcanes.domain.spell.SpellImpact;

import java.util.Set;

public final class BlazingGaleCombo implements SpellCombo {
    @Override public String id() { return "blazing-gale"; }
    @Override public String name() { return "Brasier soufflé"; }
    @Override public String description() { return "Feu + Vent : le vent propage la brûlure à trois ennemis proches."; }
    @Override public Set<String> requiredElementIds() { return Set.of("fire", "wind"); }
    @Override public void apply(SpellImpact impact) {
        impact.spreadStatus(EnemyStatusType.BURN, 3.0, 1.6, 125, 3);
    }
}
