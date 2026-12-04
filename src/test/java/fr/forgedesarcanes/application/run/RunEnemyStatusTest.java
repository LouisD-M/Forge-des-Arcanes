package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.content.enemy.AshCrawler;
import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunEnemyStatusTest {
    @Test
    void burnAndPoisonDealDamageOnlyForTheirRemainingDuration() {
        RunEnemy enemy = new RunEnemy(new AshCrawler().definition(), 100, 100);
        double initialHealth = enemy.health();
        enemy.applyStatus(EnemyStatusType.BURN, 4, 1);
        enemy.tickStatuses(.5);
        assertEquals(initialHealth - 2, enemy.health(), .001);
        enemy.tickStatuses(2);
        assertEquals(initialHealth - 4, enemy.health(), .001);
    }

    @Test
    void slowStunAndMarkChangeCombatStats() {
        RunEnemy enemy = new RunEnemy(new AshCrawler().definition(), 100, 100);
        enemy.applyStatus(EnemyStatusType.SLOW, .45, 2);
        assertEquals(.55, enemy.movementMultiplier(), .001);
        enemy.applyStatus(EnemyStatusType.STUN, 0, .5);
        assertEquals(0, enemy.movementMultiplier(), .001);
        double health = enemy.health();
        enemy.applyStatus(EnemyStatusType.MARKED, .25, 2);
        enemy.damage(20);
        assertEquals(health - 25, enemy.health(), .001);
        assertTrue(enemy.hasStatus(EnemyStatusType.MARKED));
    }
}
