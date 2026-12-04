package fr.forgedesarcanes.domain.enemy;

public interface EnemyBrain {
    String id();
    EnemyIntent decide(double enemyX, double enemyY, double playerX, double playerY, double attackRange);
}
