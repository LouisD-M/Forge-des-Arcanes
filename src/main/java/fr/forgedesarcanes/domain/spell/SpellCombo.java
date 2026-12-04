package fr.forgedesarcanes.domain.spell;

import java.util.Set;

public interface SpellCombo {
    String id();
    String name();
    String description();
    Set<String> requiredElementIds();
    void apply(SpellImpact impact);
}
