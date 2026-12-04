package fr.forgedesarcanes.content.spell.pattern;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultSpellPatternsTest {
    @Test
    void exposesSeveralEditableStartingPatterns() {
        assertTrue(DefaultSpellPatterns.all().size() >= 7);
    }

    @Test
    void eachPatternHasNormalizedPointsAndAShape() {
        for (var pattern : DefaultSpellPatterns.all()) {
            assertTrue(pattern.points().size() >= 2, pattern.name());
            assertTrue(pattern.points().stream().allMatch(p -> p.x() >= 0 && p.x() <= 1
                    && p.y() >= 0 && p.y() <= 1), pattern.name());
            assertTrue(!pattern.shapeId().isBlank(), pattern.name());
        }
        assertEquals(DefaultSpellPatterns.all().size(),
                DefaultSpellPatterns.all().stream().map(p -> p.id()).distinct().count());
    }
}
