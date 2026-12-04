package fr.forgedesarcanes.application.catalog;

import fr.forgedesarcanes.domain.character.*;
import fr.forgedesarcanes.domain.enemy.EnemyDefinition;
import fr.forgedesarcanes.domain.enemy.EnemySkillshotDefinition;
import fr.forgedesarcanes.domain.spell.*;
import fr.forgedesarcanes.domain.world.WorldDefinition;

import java.util.List;

public interface GameCatalog {
    List<CharacterDefinition> characters();
    List<CharacterClassDefinition> classes();
    List<SkinDefinition> skins();
    List<SpellElement> elements();
    List<SpellShape> shapes();
    List<EnemyDefinition> enemies();
    List<WorldDefinition> worlds();
    default List<SpellCombo> combos() { return List.of(); }
    default List<EnemySkillshotDefinition> enemySkillshots() { return List.of(); }
}
