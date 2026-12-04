package fr.forgedesarcanes.content.spell.element;

import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.spell.SpellImpact;

public final class ShadowElement implements SpellElement {
    @Override public String id() { return "shadow"; }
    @Override public String name() { return "Ombre"; }
    @Override public String description() { return "Rend une partie des dégâts au joueur, avec une limite par sort."; }

    @Override public void onHit(SpellImpact impact) {
        impact.healPlayer(impact.baseDamage() * .1);
    }
    @Override public String toString() { return name(); }
}
