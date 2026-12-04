package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.BossBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class StormKnight implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("storm-knight", "Chevalier de l’Orage", "Boss de la Citadelle de l’Orage.",
                1700, 40, 24, 150, "#667FC4", EnemyRole.BOSS, new BossBrain());
    }
}
