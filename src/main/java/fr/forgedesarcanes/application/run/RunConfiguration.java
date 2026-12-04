package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.domain.character.CharacterClassDefinition;
import fr.forgedesarcanes.domain.character.PlayerSkin;
import fr.forgedesarcanes.domain.spell.SpellPreset;

import java.util.List;

public record RunConfiguration(
        CharacterClassDefinition characterClass,
        List<SpellPreset> spells,
        PlayerSkin playerSkin
) {
    public RunConfiguration {
        if (characterClass == null) throw new IllegalArgumentException("A class must be selected");
        spells = List.copyOf(spells);
        if (spells.isEmpty()) throw new IllegalArgumentException("Select or create at least one spell");
        if (spells.size() > 3) throw new IllegalArgumentException("A run can equip at most three spells");
    }

    public RunConfiguration(CharacterClassDefinition characterClass, List<SpellPreset> spells) {
        this(characterClass, spells, null);
    }
}
