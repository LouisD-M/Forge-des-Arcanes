package fr.forgedesarcanes.content.skin;

import fr.forgedesarcanes.domain.character.SkinDefinition;

public final class DefaultSkin {
    public SkinDefinition definition() {
        return new SkinDefinition("default", "Apparence de base", "wanderer", "assets/skins/default");
    }
}
