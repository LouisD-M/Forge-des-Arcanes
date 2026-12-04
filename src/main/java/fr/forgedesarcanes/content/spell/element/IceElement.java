package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;

public final class IceElement implements SpellElement {
    @Override public String id() { return "ice"; }
    @Override public String name() { return "Glace"; }
    @Override public String description() { return "Ralentit les ennemis touchés."; }
    @Override public String toString() { return name(); }
}
