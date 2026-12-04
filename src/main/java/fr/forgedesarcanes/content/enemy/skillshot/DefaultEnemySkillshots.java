package fr.forgedesarcanes.content.enemy.skillshot;

import fr.forgedesarcanes.domain.enemy.EnemySkillshotDefinition;
import fr.forgedesarcanes.domain.enemy.EnemySkillshotPattern;

import java.util.List;

/** Quinze attaques télégraphiées partagées par les ennemis, puis tirées au hasard. */
public final class DefaultEnemySkillshots {
    private static final List<EnemySkillshotDefinition> SKILLS = List.of(
            skill("ember-line", "Trait ardent", EnemySkillshotPattern.LINE, "fire", "#FFB832", 58, 9, .34, 2.4),
            skill("frost-lance", "Lance de givre", EnemySkillshotPattern.LINE, "ice", "#EAF8FF", 76, 11, .38, 2.8),
            skill("venom-spike", "Pointe toxique", EnemySkillshotPattern.LINE, "poison", "#A7E64C", 62, 9, .34, 2.5),
            skill("shadow-spear", "Lance d'ombre", EnemySkillshotPattern.LINE, "shadow", "#9B72F2", 92, 12, .43, 3.0),
            skill("arcane-ray", "Rayon arcanique", EnemySkillshotPattern.LINE, "arcane", "#FF6BD6", 70, 10, .38, 2.7),
            skill("cinder-mark", "Marque de braise", EnemySkillshotPattern.CIRCLE, "fire", "#FF9A32", 82, 11, .40, 2.8),
            skill("meteor-mark", "Impact météorique", EnemySkillshotPattern.CIRCLE, "fire", "#FF583D", 142, 18, .46, 3.8),
            skill("venom-pool", "Bassin de poison", EnemySkillshotPattern.CIRCLE, "poison", "#91D744", 112, 13, .45, 3.4),
            skill("earthquake", "Frappe tellurique", EnemySkillshotPattern.CIRCLE, "earth", "#C28A5C", 126, 15, .48, 3.6),
            skill("thunder-cross", "Croix électrique", EnemySkillshotPattern.CROSS, "lightning", "#BA77FF", 92, 12, .42, 3.2),
            skill("wind-cross", "Croix de vent", EnemySkillshotPattern.CROSS, "wind", "#46DCCB", 76, 9, .36, 2.9),
            skill("thorn-cone", "Éventail de ronces", EnemySkillshotPattern.CONE, "earth", "#B5895F", 92, 12, .39, 3.0),
            skill("lunar-cone", "Cône lunaire", EnemySkillshotPattern.CONE, "shadow", "#8771E8", 118, 14, .44, 3.4),
            skill("storm-ring", "Anneau d'orage", EnemySkillshotPattern.RING, "lightning", "#C58BFF", 104, 13, .44, 3.5),
            skill("prism-fan", "Salve prismatique", EnemySkillshotPattern.FAN, "light", "#FFF0A1", 98, 13, .41, 3.2)
    );

    private DefaultEnemySkillshots() {}

    public static List<EnemySkillshotDefinition> all() { return SKILLS; }

    private static EnemySkillshotDefinition skill(String id, String name, EnemySkillshotPattern pattern,
                                                   String element, String color, double size,
                                                   double damage, double windup, double cooldown) {
        return new EnemySkillshotDefinition(id, name, pattern, element, color, size, damage, windup, cooldown);
    }
}
