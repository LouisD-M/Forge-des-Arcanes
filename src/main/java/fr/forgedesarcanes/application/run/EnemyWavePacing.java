package fr.forgedesarcanes.application.run;

/** Règle de progression indépendante du rendu et des définitions d'ennemis. */
public final class EnemyWavePacing {
    public static final int MAX_ACTIVE_ENEMIES = 36;
    private static final double BASE_INTERVAL_SECONDS = .95;
    private static final double MIN_INTERVAL_SECONDS = .32;

    private EnemyWavePacing() {}

    public static double spawnIntervalSeconds(double worldElapsedSeconds, int worldIndex) {
        double elapsed = Math.max(0, worldElapsedSeconds);
        int world = Math.max(0, worldIndex);
        double interval = BASE_INTERVAL_SECONDS - world * .10 - elapsed * .0025;
        return Math.max(MIN_INTERVAL_SECONDS, interval);
    }

    public static double enemiesPerMinute(double worldElapsedSeconds, int worldIndex) {
        return 60.0 / spawnIntervalSeconds(worldElapsedSeconds, worldIndex);
    }
}
