package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.ChaseBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class IronSentinel implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("iron-sentinel", "Sentinelle de fer", "Lent et fortement protégé.",
                74, 30, 15, 7, "#788A9D", EnemyRole.ELITE, new ChaseBrain());
    }
}
