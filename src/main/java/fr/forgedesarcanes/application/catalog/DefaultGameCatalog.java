package fr.forgedesarcanes.application.catalog;

import fr.forgedesarcanes.content.character.BaseMage;
import fr.forgedesarcanes.content.characterclass.*;
import fr.forgedesarcanes.content.enemy.*;
import fr.forgedesarcanes.content.enemy.skillshot.DefaultEnemySkillshots;
import fr.forgedesarcanes.content.skin.DefaultSkin;
import fr.forgedesarcanes.content.spell.element.*;
import fr.forgedesarcanes.content.spell.combo.*;
import fr.forgedesarcanes.content.spell.shape.*;
import fr.forgedesarcanes.domain.character.*;
import fr.forgedesarcanes.domain.enemy.*;
import fr.forgedesarcanes.domain.spell.*;
import fr.forgedesarcanes.domain.world.WorldDefinition;

import java.util.List;

public final class DefaultGameCatalog implements GameCatalog {
    private final List<CharacterDefinition> characters = List.of(new BaseMage().definition());
    private final List<CharacterClassDefinition> classes = List.of(
            new ArcanistClass().definition(), new NomadClass().definition(), new GuardianClass().definition());
    private final List<SkinDefinition> skins = List.of(new DefaultSkin().definition());
    private final List<EnemySkillshotDefinition> enemySkillshots = DefaultEnemySkillshots.all();
    private final List<SpellCombo> combos = List.of(
            new BlazingGaleCombo(), new FrozenCircuitCombo(), new ConductiveTideCombo());
    private final List<SpellElement> elements = List.of(
            new FireElement(), new IceElement(), new LightningElement(), new WindElement(),
            new WaterElement(), new EarthElement(), new PoisonElement(), new ShadowElement(),
            new ArcaneElement(), new LightElement());
    private final List<SpellShape> shapes = List.of(new LineShape(), new CircleShape(), new FreeformShape());
    private final List<EnemyDefinition> enemies = List.of(
            new AshCrawler().definition(), new CinderBat().definition(), new AshCaster().definition(), new AshGolem().definition(),
            new ForestWolf().definition(), new Thornling().definition(), new MireWisp().definition(), new ThornMother().definition(),
            new StormDrone().definition(), new IronSentinel().definition(), new StormMage().definition(), new StormKnight().definition());
    private final List<WorldDefinition> worlds = List.of(
            new WorldDefinition("ash-ruins", "Ruines des Cendres", "Une ancienne cité dévorée par le feu.",
                    "Fissures brûlantes annoncées au sol.", "#35231F", List.of("ash-crawler", "cinder-bat", "ash-caster"), "ash-golem"),
            new WorldDefinition("whispering-forest", "Forêt des Murmures", "Une forêt dense envahie de ronces.",
                    "Racines ralentissantes.", "#1D3227", List.of("forest-wolf", "thornling", "mire-wisp"), "thorn-mother"),
            new WorldDefinition("storm-citadel", "Citadelle de l’Orage", "Une forteresse battue par les éclairs.",
                    "Éclairs annoncés au sol.", "#202B3D", List.of("storm-drone", "iron-sentinel", "storm-mage"), "storm-knight")
    );

    @Override public List<CharacterDefinition> characters() { return characters; }
    @Override public List<CharacterClassDefinition> classes() { return classes; }
    @Override public List<SkinDefinition> skins() { return skins; }
    @Override public List<SpellElement> elements() { return elements; }
    @Override public List<SpellShape> shapes() { return shapes; }
    @Override public List<EnemyDefinition> enemies() { return enemies; }
    @Override public List<WorldDefinition> worlds() { return worlds; }
    @Override public List<SpellCombo> combos() { return combos; }
    @Override public List<EnemySkillshotDefinition> enemySkillshots() { return enemySkillshots; }
}
