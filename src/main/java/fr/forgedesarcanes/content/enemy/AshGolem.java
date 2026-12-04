package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.BossBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class AshGolem implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("ash-golem", "Golem des Cendres", "Boss des Ruines des Cendres.",
                1200, 25, 22, 100, "#A64535", EnemyRole.BOSS, new BossBrain());
    }
}
