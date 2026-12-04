package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.RangedBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class StormMage implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("storm-mage", "Mage de l’orage", "Maintient sa distance et tire des éclairs.",
                30, 34, 9, 6, "#879CE8", EnemyRole.COMMON, new RangedBrain());
    }
}
