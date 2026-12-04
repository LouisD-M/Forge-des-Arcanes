package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.RangedBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class AshCaster implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("ash-caster", "Pyromancien des cendres", "Lance des attaques à distance.",
                24, 28, 8, 4, "#D98A52", EnemyRole.COMMON, new RangedBrain());
    }
}
