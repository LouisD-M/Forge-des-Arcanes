package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.FastChaseBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class CinderBat implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("cinder-bat", "Chauve-souris de braise", "Rapide, mais fragile.",
                12, 88, 5, 2, "#F39B58", EnemyRole.COMMON, new FastChaseBrain());
    }
}
