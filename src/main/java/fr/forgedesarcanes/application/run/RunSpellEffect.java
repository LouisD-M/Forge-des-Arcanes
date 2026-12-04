package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.domain.spell.SpellPreset;

/** Données temporaires d'un sort lancé, conservées le temps de son animation. */
public record RunSpellEffect(
        SpellPreset preset,
        double originX,
        double originY,
        double aimX,
        double aimY,
        double remainingSeconds,
        double durationSeconds
) {
    public RunSpellEffect {
        if (preset == null) throw new IllegalArgumentException("A spell preset is required");
        if (durationSeconds <= 0 || remainingSeconds < 0 || remainingSeconds > durationSeconds) {
            throw new IllegalArgumentException("Invalid spell effect duration");
        }
    }

    public RunSpellEffect advance(double elapsedSeconds) {
        return new RunSpellEffect(preset, originX, originY, aimX, aimY,
                Math.max(0, remainingSeconds - elapsedSeconds), durationSeconds);
    }

    public double opacity() {
        return remainingSeconds / durationSeconds;
    }

    public boolean finished() {
        return remainingSeconds <= 0;
    }
}
