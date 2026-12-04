package fr.forgedesarcanes.content.characterclass;

import fr.forgedesarcanes.domain.character.CharacterClassDefinition;

public final class GuardianClass {
    public CharacterClassDefinition definition() {
        return new CharacterClassDefinition("guardian", "Gardien", "Résistant, mais plus lent.", 1.25, 0.85, 0.95);
    }
}
