package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.RangedBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class StormDrone implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("storm-drone", "Drone d’orage", "Maintient ses distances et attaque à distance.",
                20, 48, 6, 4, "#6A9BCC", EnemyRole.COMMON, new RangedBrain());
    }
}
