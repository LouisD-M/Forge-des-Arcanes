package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.ChaseBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class Thornling implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("thornling", "Roncier", "Créature lente et résistante.",
                52, 35, 12, 5, "#4D8050", EnemyRole.COMMON, new ChaseBrain());
    }
}
