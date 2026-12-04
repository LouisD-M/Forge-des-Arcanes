package fr.forgedesarcanes.domain.spell;

public interface SpellElement {
    String id();
    String name();
    String description();
    default void onHit(SpellImpact impact) { }
}
