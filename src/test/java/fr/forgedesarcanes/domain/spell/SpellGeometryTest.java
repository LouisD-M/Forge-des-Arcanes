package fr.forgedesarcanes.domain.spell;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpellGeometryTest {
    private static final List<SpellPoint> HALF_WIDTH_LINE = List.of(
            new SpellPoint(.5, .5), new SpellPoint(.96, .5));

    @Test
    void lineSizeLabelMatchesItsHitboxAndRenderLength() {
        assertEquals("Ligne 285 × 68 px", SpellGeometry.sizeLabel("line", HALF_WIDTH_LINE));
    }

    @Test
    void circleSizeLabelShowsItsFullDiameter() {
        assertEquals("Cercle Ø 478 px", SpellGeometry.sizeLabel("circle", HALF_WIDTH_LINE));
    }

    @Test
    void freeformSizeLabelShowsMaximumReach() {
        assertEquals("Forme ~ Ø 460 px", SpellGeometry.sizeLabel("freeform", HALF_WIDTH_LINE));
    }
}
