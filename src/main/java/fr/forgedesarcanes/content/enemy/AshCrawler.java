package fr.forgedesarcanes.content.enemy;

import fr.forgedesarcanes.content.brain.ChaseBrain;
import fr.forgedesarcanes.domain.enemy.*;

public final class AshCrawler implements EnemyArchetype {
    @Override public EnemyDefinition definition() {
        return new EnemyDefinition("ash-crawler", "Rampant de cendre", "Avance lentement vers le joueur.",
                28, 42, 8, 3, "#C96A43", EnemyRole.COMMON, new ChaseBrain());
    }
}
