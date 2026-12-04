package fr.forgedesarcanes.content.spell.combo;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellCombo;
import fr.forgedesarcanes.domain.spell.SpellImpact;

import java.util.Set;

public final class ConductiveTideCombo implements SpellCombo {
    @Override public String id() { return "conductive-tide"; }
    @Override public String name() { return "Marée conductrice"; }
    @Override public String description() { return "Eau + Éclair : l'état trempé amplifie l'éclair et sa propagation."; }
    @Override public Set<String> requiredElementIds() { return Set.of("water", "lightning"); }
    @Override public void apply(SpellImpact impact) {
        if (!impact.hasStatus(EnemyStatusType.SOAKED)) return;
        impact.bonusDamage(impact.baseDamage() * .2);
        impact.consumeStatus(EnemyStatusType.SOAKED);
        impact.chainDamage(impact.baseDamage() * .45, 2, 175);
    }
}
