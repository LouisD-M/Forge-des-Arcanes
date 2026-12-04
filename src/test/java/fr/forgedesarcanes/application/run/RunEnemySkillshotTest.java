package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.content.enemy.skillshot.DefaultEnemySkillshots;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunEnemySkillshotTest {
    @Test
    void largerSkillshotGetsLongerWarningTime() {
        var definition = DefaultEnemySkillshots.all().getFirst();
        var small = new RunEnemySkillshot(definition, 100, 100, 300, 100, 1, 0, .7);
        var large = new RunEnemySkillshot(definition, 100, 100, 300, 100, 1, 0, 1.5);
        assertTrue(large.windupRemainingSeconds() > small.windupRemainingSeconds());
    }

    @Test
    void lineTelegraphMatchesItsDodgeArea() {
        var definition = DefaultEnemySkillshots.all().getFirst();
        var shot = new RunEnemySkillshot(definition, 100, 100, 300, 100, 1, 0, 1);
        assertTrue(shot.hits(160, 100));
        assertFalse(shot.hits(160, 160));
    }

    @Test
    void skillshotImpactsOnlyAfterItsWarning() {
        var definition = DefaultEnemySkillshots.all().getFirst();
        var shot = new RunEnemySkillshot(definition, 100, 100, 300, 100, 1, 0, 1);
        double delay = shot.windupRemainingSeconds();
        assertFalse(shot.advance(delay - .05));
        assertTrue(shot.advance(.1));
        assertTrue(shot.impacted());
    }
}
