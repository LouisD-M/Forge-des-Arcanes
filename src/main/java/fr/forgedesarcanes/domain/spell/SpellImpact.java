package fr.forgedesarcanes.domain.spell;

import fr.forgedesarcanes.domain.enemy.EnemyStatusType;

import java.util.Set;

/** API stable offerte aux effets d'éléments et aux synergies. */
public interface SpellImpact {
    double baseDamage();
    Set<String> elementIds();
    boolean hasStatus(EnemyStatusType status);
    double statusMagnitude(EnemyStatusType status);
    void applyStatus(EnemyStatusType status, double magnitude, double durationSeconds);
    void consumeStatus(EnemyStatusType status);
    void bonusDamage(double amount);
    void chainDamage(double amount, int maxTargets, double radius);
    void spreadStatus(EnemyStatusType status, double magnitude, double durationSeconds, double radius, int maxTargets);
    void knockback(double distance);
    void healPlayer(double amount);
}
