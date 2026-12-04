package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.domain.character.CharacterClassDefinition;

public record RunConfiguration(CharacterClassDefinition characterClass) {
    public RunConfiguration {
        if (characterClass == null) throw new IllegalArgumentException("A class must be selected");
    }
}
