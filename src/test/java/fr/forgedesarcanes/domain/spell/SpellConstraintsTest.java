package fr.forgedesarcanes.domain.spell;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SpellConstraintsTest {
    private static List<SpellPoint> lineTo(double x) {
        return List.of(new SpellPoint(0.5, 0.5), new SpellPoint(x, 0.5));
    }

    @Test
    void moreElementsRequireLongerCooldown() {
        double one = SpellConstraints.minimumCooldown("line", lineTo(0.7), 1);
        double four = SpellConstraints.minimumCooldown("line", lineTo(0.7), 4);
        assertTrue(four > one);
    }

    @Test
    void largerDrawRequiresLongerCooldown() {
        double shortDraw = SpellConstraints.minimumCooldown("line", lineTo(0.58), 1);
        double longDraw = SpellConstraints.minimumCooldown("line", lineTo(0.98), 1);
        assertTrue(longDraw > shortDraw);
    }

    @Test
    void validatesCooldownInHalfSecondIncrements() {
        double minimum = SpellConstraints.minimumCooldown("circle", lineTo(0.8), 2);
        assertEquals(0.0, minimum * 2 - Math.floor(minimum * 2), 0.000001);
    }

    @Test
    void rejectsPresetBelowCalculatedMinimum() {
        List<SpellPoint> points = lineTo(0.95);
        double minimum = SpellConstraints.minimumCooldown("line", points, 3);
        assertThrows(IllegalArgumentException.class, () ->
                new SpellPreset("test", "Test", "line", List.of("fire", "ice", "wind"), points, minimum - 0.5));
    }

    @Test
    void acceptsPresetAtCalculatedMinimum() {
        List<SpellPoint> points = lineTo(0.7);
        double minimum = SpellConstraints.minimumCooldown("line", points, 2);
        assertDoesNotThrow(() ->
                new SpellPreset("test", "Test", "line", List.of("fire", "ice"), points, minimum));
    }
}
