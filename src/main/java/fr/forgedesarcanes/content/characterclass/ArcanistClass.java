package fr.forgedesarcanes.content.characterclass;

import fr.forgedesarcanes.domain.character.CharacterClassDefinition;

public final class ArcanistClass {
    public CharacterClassDefinition definition() {
        return new CharacterClassDefinition("arcanist", "Arcaniste", "Sorts puissants, santé réduite.", 0.85, 1, 1.2);
    }
}
