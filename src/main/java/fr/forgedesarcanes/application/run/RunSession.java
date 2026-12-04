package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.domain.character.CharacterClassDefinition;
import fr.forgedesarcanes.domain.enemy.*;
import fr.forgedesarcanes.domain.world.WorldDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class RunSession {
    private final GameCatalog catalog;
    private final CharacterClassDefinition characterClass;
    private final Random random = new Random();
    private final List<RunEnemy> enemies = new ArrayList<>();
    private int worldIndex;
    private int level = 1;
    private int experience;
    private int nextLevelExperience = 12;
    private double playerX;
    private double playerY;
    private double health = 100;
    private double maxHealth = 100;
    private double speed = 230;
    private double spellPower = 1;
    private double spawnTimer;
    private double spellTimer;
    private double worldTimer;
    private double damageCooldown;
    private double spellFlashTimer;
    private double spellFlashX;
    private double spellFlashY;
    private boolean bossSpawned;
    private boolean levelUpPending;
    private boolean finished;
    private boolean victory;

    public RunSession(GameCatalog catalog, RunConfiguration configuration, int width, int height) {
        this.catalog = catalog;
        this.characterClass = configuration.characterClass();
        maxHealth *= characterClass.healthMultiplier();
        health = maxHealth;
        speed *= characterClass.speedMultiplier();
        spellPower = characterClass.spellPowerMultiplier();
        playerX = width / 2.0;
        playerY = height / 2.0;
    }

    public void update(double dt, boolean up, boolean down, boolean left, boolean right, int width, int height) {
        if (finished || levelUpPending || catalog.worlds().isEmpty()) return;
        double dx = (right ? 1 : 0) - (left ? 1 : 0);
        double dy = (down ? 1 : 0) - (up ? 1 : 0);
        double length = Math.hypot(dx, dy);
        if (length > 0) {
            playerX += dx / length * speed * dt;
            playerY += dy / length * speed * dt;
        }
        playerX = clamp(playerX, 22, width - 22);
        playerY = clamp(playerY, 62, height - 22);
        damageCooldown = Math.max(0, damageCooldown - dt);
        spellFlashTimer = Math.max(0, spellFlashTimer - dt);
        worldTimer += dt;
        spawnTimer -= dt;
        spellTimer -= dt;

        if (spawnTimer <= 0 && enemies.size() < 22) {
            spawnRegularEnemy(width, height);
            spawnTimer = Math.max(0.55, 1.35 - worldIndex * 0.15);
        }
        WorldDefinition world = currentWorld();
        if (!bossSpawned && worldTimer >= 24) {
            spawnEnemy(findEnemy(world.bossId()), width, height, true);
            bossSpawned = true;
        }

        for (RunEnemy enemy : List.copyOf(enemies)) updateEnemy(enemy, dt);
        enemies.removeIf(enemy -> enemy.health() <= 0);
        if (spellTimer <= 0 && !enemies.isEmpty()) castStarterSpell();
        if (health <= 0) {
            health = 0;
            finished = true;
            victory = false;
        }
        if (bossSpawned && enemies.stream().noneMatch(e -> e.definition().role() == EnemyRole.BOSS)) {
            advanceWorld();
        }
    }

    private void updateEnemy(RunEnemy enemy, double dt) {
        double attackRange = enemy.definition().role() == EnemyRole.BOSS ? 210 : 270;
        EnemyIntent intent = enemy.definition().brain().decide(
                enemy.x(), enemy.y(), playerX, playerY, attackRange);
        double slowMultiplier = 1.0;
        double moveX = intent.directionX();
        double moveY = intent.directionY();
        if (enemy.attackCooldown() <= 0 && intent.attack()) {
            double distance = Math.hypot(playerX - enemy.x(), playerY - enemy.y());
            if (distance < attackRange && damageCooldown <= 0) {
                health -= enemy.definition().contactDamage();
                damageCooldown = 0.55;
            }
            enemy.resetAttackCooldown();
        }
        enemy.tickCooldown(dt);
        enemy.move(moveX * enemy.definition().moveSpeed() * slowMultiplier * dt,
                moveY * enemy.definition().moveSpeed() * slowMultiplier * dt);
    }

    private void castStarterSpell() {
        RunEnemy target = enemies.stream()
                .filter(e -> Math.hypot(e.x() - playerX, e.y() - playerY) < 340)
                .min((a, b) -> Double.compare(
                        Math.hypot(a.x() - playerX, a.y() - playerY),
                        Math.hypot(b.x() - playerX, b.y() - playerY)))
                .orElse(null);
        spellTimer = 0.72;
        if (target == null) return;
        target.damage(34 * spellPower);
        spellFlashX = target.x();
        spellFlashY = target.y();
        spellFlashTimer = 0.18;
        if (target.health() <= 0) {
            experience += target.definition().xpReward();
            if (experience >= nextLevelExperience) {
                experience -= nextLevelExperience;
                level++;
                nextLevelExperience = level * 12;
                levelUpPending = true;
            }
        }
    }

    private void spawnRegularEnemy(int width, int height) {
        List<String> enemyIds = currentWorld().enemyIds();
        if (enemyIds.isEmpty()) return;
        String id = enemyIds.get(random.nextInt(enemyIds.size()));
        spawnEnemy(findEnemy(id), width, height, false);
    }

    private void spawnEnemy(EnemyDefinition definition, int width, int height, boolean boss) {
        if (definition == null) return;
        int side = random.nextInt(4);
        double x = side == 0 ? -12 : side == 1 ? width + 12 : random.nextDouble() * width;
        double y = side == 2 ? -12 : side == 3 ? height + 12 : 60 + random.nextDouble() * Math.max(1, height - 60);
        enemies.add(new RunEnemy(definition, x, y));
    }

    private EnemyDefinition findEnemy(String id) {
        return catalog.enemies().stream().filter(e -> e.id().equals(id)).findFirst().orElse(null);
    }

    private void advanceWorld() {
        if (worldIndex + 1 >= catalog.worlds().size()) {
            finished = true;
            victory = true;
            return;
        }
        worldIndex++;
        worldTimer = 0;
        spawnTimer = 1.0;
        bossSpawned = false;
        enemies.clear();
        health = Math.min(maxHealth, health + maxHealth * 0.25);
    }

    public void applyUpgrade(int choice) {
        if (!levelUpPending) return;
        switch (choice) {
            case 0 -> spellPower *= 1.2;
            case 1 -> { maxHealth += 20; health = Math.min(maxHealth, health + 20); }
            case 2 -> speed *= 1.12;
            default -> { }
        }
        levelUpPending = false;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public WorldDefinition currentWorld() { return catalog.worlds().get(worldIndex); }
    public List<RunEnemy> enemies() { return List.copyOf(enemies); }
    public double playerX() { return playerX; }
    public double playerY() { return playerY; }
    public double health() { return health; }
    public double maxHealth() { return maxHealth; }
    public int level() { return level; }
    public int experience() { return experience; }
    public int nextLevelExperience() { return nextLevelExperience; }
    public double worldTimer() { return worldTimer; }
    public double spellFlashTimer() { return spellFlashTimer; }
    public double spellFlashX() { return spellFlashX; }
    public double spellFlashY() { return spellFlashY; }
    public boolean levelUpPending() { return levelUpPending; }
    public boolean finished() { return finished; }
    public boolean victory() { return victory; }
    public String className() { return characterClass.name(); }
}
