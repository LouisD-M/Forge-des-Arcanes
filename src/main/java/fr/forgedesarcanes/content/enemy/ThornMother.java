package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.BossBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class ThornMother implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("thorn-mother", "Mère des Ronces", "Boss de la Forêt des Murmures.",
                1450, 28, 20, 120, "#397448", EnemyRole.BOSS, new BossBrain());
    }
}
