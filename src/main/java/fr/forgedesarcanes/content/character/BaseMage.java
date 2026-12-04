package fr.forgedesarcanes.content.character;

import fr.forgedesarcanes.domain.character.CharacterDefinition;

public final class BaseMage {
    public CharacterDefinition definition() {
        return new CharacterDefinition("wanderer", "Voyageur", "Un mage prêt à explorer les mondes.", "default");
    }
}
