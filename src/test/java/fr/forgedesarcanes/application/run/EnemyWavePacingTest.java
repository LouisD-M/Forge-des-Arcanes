package fr.forgedesarcanes.application.run;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemyWavePacingTest {
    @Test
    void spawnRateIncreasesOverTime() {
        assertTrue(EnemyWavePacing.enemiesPerMinute(60, 0)
                > EnemyWavePacing.enemiesPerMinute(0, 0));
    }

    @Test
    void laterWorldStartsWithMorePressure() {
        assertTrue(EnemyWavePacing.enemiesPerMinute(0, 1)
                > EnemyWavePacing.enemiesPerMinute(0, 0));
    }

    @Test
    void activeEnemyLimitIsThirtySix() {
        assertEquals(36, EnemyWavePacing.MAX_ACTIVE_ENEMIES);
    }
}
