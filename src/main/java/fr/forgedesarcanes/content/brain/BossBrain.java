package fr.forgedesarcanes.content.brain;

import fr.forgedesarcanes.domain.enemy.EnemyBrain;

public final class BossBrain implements EnemyBrain {
    @Override public String id() { return "boss"; }
}
