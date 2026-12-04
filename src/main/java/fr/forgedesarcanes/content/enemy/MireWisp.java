package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.RangedBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class MireWisp implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("mire-wisp", "Esprit des marais", "Flotte à distance et harcèle le joueur.",
                32, 46, 7, 5, "#79B89A", EnemyRole.COMMON, new RangedBrain());
    }
}
