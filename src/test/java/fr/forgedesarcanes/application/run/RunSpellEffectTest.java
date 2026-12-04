package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.content.spell.shape.LineShape;
import fr.forgedesarcanes.domain.spell.SpellBehavior;
import fr.forgedesarcanes.domain.spell.SpellPoint;
import fr.forgedesarcanes.domain.spell.SpellPreset;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunSpellEffectTest {
    private static final List<SpellPoint> LINE =
            List.of(new SpellPoint(.5, .5), new SpellPoint(.96, .5));

    @Test
    void traversingSpellMovesTheDrawnShapeAcrossTheArena() {
        SpellPreset preset = new SpellPreset("test", "Trait", "line", List.of("fire"),
                LINE, 4.0, SpellBehavior.TRAVERSING);
        RunSpellEffect effect = new RunSpellEffect(preset, new LineShape(),
                300, 300, 600, 300, 1024, 700, 60);

        effect.advance(.1, 300, 300, List.of());

        assertTrue(effect.originX() > 300);
        assertEquals(60, effect.damagePerHit());
    }

    @Test
    void persistentBehaviorsSplitOneCastAcrossTheirPulses() {
        SpellPreset preset = new SpellPreset("test", "Zone", "line", List.of("fire"),
                LINE, 4.0, SpellBehavior.PULSING_ZONE);
        RunSpellEffect effect = new RunSpellEffect(preset, new LineShape(),
                300, 300, 600, 300, 1024, 700, 60);

        assertEquals(15, effect.damagePerHit());
    }
}
