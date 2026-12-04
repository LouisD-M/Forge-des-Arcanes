package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.FastChaseBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class ForestWolf implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("forest-wolf", "Loup des brumes", "Fond sur le joueur.",
                24, 96, 7, 3, "#6D9B6C", EnemyRole.COMMON, new FastChaseBrain());
    }
}
