package fr.forgedesarcanes.content.characterclass;

import fr.forgedesarcanes.domain.character.CharacterClassDefinition;

public final class NomadClass {
    public CharacterClassDefinition definition() {
        return new CharacterClassDefinition("nomad", "Nomade", "Déplacement rapide, puissance équilibrée.", 1, 1.18, 0.95);
    }
}
