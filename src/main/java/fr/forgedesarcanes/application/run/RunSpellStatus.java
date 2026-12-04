package fr.forgedesarcanes.application.run;

import java.util.List;

/** Informations à afficher dans l'interface pour un sort équipé. */
public record RunSpellStatus(
        String name,
        List<String> elementIds,
        double cooldownRemainingSeconds,
        double cooldownDurationSeconds,
        String sizeLabel
) {
    public RunSpellStatus {
        elementIds = List.copyOf(elementIds);
    }
}
