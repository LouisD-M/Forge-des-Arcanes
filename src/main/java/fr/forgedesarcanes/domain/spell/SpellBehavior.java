package fr.forgedesarcanes.domain.spell;

/** Décrit comment le tracé du joueur se déplace et applique ses impacts. */
public enum SpellBehavior {
    TRAVERSING("Tir traversant", "Le tracé part du joueur et avance jusqu'au bord de l'arène.", 0.0, 1.0, 0.0),
    ORBIT("Aura orbitante", "Le tracé tourne autour du joueur et peut toucher plusieurs fois.", 1.8, 0.22, 0.34),
    PULSING_ZONE("Zone à impulsions", "La forme apparaît près d'un ennemi et frappe plusieurs fois.", 1.6, 0.25, 0.38);

    private final String label;
    private final String description;
    private final double durationSeconds;
    private final double damageMultiplier;
    private final double pulseIntervalSeconds;

    SpellBehavior(String label, String description, double durationSeconds,
                  double damageMultiplier, double pulseIntervalSeconds) {
        this.label = label;
        this.description = description;
        this.durationSeconds = durationSeconds;
        this.damageMultiplier = damageMultiplier;
        this.pulseIntervalSeconds = pulseIntervalSeconds;
    }

    public String label() { return label; }
    public String description() { return description; }
    public double durationSeconds() { return durationSeconds; }
    public double damageMultiplier() { return damageMultiplier; }
    public double pulseIntervalSeconds() { return pulseIntervalSeconds; }

    public static SpellBehavior defaultForShape(String shapeId) {
        return switch (shapeId) {
            case "circle" -> ORBIT;
            case "freeform" -> PULSING_ZONE;
            default -> TRAVERSING;
        };
    }

    @Override public String toString() { return label; }
}
