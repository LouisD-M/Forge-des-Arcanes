package fr.forgedesarcanes.content.enemy.skillshot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class DefaultEnemySkillshotsTest {
    @Test
    void providesFifteenDistinctEnemyAttacks() {
        assertEquals(15, DefaultEnemySkillshots.all().size());
        assertEquals(15, DefaultEnemySkillshots.all().stream().map(s -> s.id()).distinct().count());
    }

    @Test
    void attacksUseMultipleReadablePatterns() {
        assertNotEquals(1, DefaultEnemySkillshots.all().stream().map(s -> s.pattern()).distinct().count());
    }
}
