package fr.forgedesarcanes.content.spell.combo;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellCombo;
import fr.forgedesarcanes.domain.spell.SpellImpact;

import java.util.Set;

public final class FrozenCircuitCombo implements SpellCombo {
    @Override public String id() { return "frozen-circuit"; }
    @Override public String name() { return "Circuit gelé"; }
    @Override public String description() { return "Glace + Éclair : une cible ralentie est étourdie et subit un impact bonus."; }
    @Override public Set<String> requiredElementIds() { return Set.of("ice", "lightning"); }
    @Override public void apply(SpellImpact impact) {
        if (impact.hasStatus(EnemyStatusType.SLOW)) {
            impact.applyStatus(EnemyStatusType.STUN, 0, .4);
            impact.bonusDamage(impact.baseDamage() * .2);
        }
    }
}
