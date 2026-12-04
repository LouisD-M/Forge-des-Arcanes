package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.domain.character.CharacterClassDefinition;
import fr.forgedesarcanes.domain.enemy.EnemyDefinition;
import fr.forgedesarcanes.domain.enemy.EnemyIntent;
import fr.forgedesarcanes.domain.spell.SpellPreset;
import fr.forgedesarcanes.domain.spell.SpellGeometry;
import fr.forgedesarcanes.domain.spell.SpellShape;
import fr.forgedesarcanes.domain.world.WorldDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class RunSession {
    private static final double SPELL_EFFECT_DURATION = 0.9;

    private final GameCatalog catalog;
    private final CharacterClassDefinition characterClass;
    private final List<ActiveSpell> spells = new ArrayList<>();
    private final List<RunSpellEffect> spellEffects = new ArrayList<>();
    private final Random random = new Random();
    private final List<RunEnemy> enemies = new ArrayList<>();
    private int worldIndex, level = 1, experience, nextLevelExperience = 12;
    private double playerX, playerY, health = 100, maxHealth = 100, speed = 230, spellPower = 1;
    private double spawnTimer, worldTimer, damageCooldown, spellFlashTimer, spellFlashX, spellFlashY;
    private double playerDamageFlashTimer;
    private double lastDamageMessageTimer;
    private double spawnGraceTimer = 3.0;
    private String lastDamageSource = "";
    private boolean bossSpawned, levelUpPending, finished, victory;

    public RunSession(GameCatalog catalog, RunConfiguration configuration, int width, int height) {
        this.catalog = catalog;
        this.characterClass = configuration.characterClass();
        maxHealth *= characterClass.healthMultiplier();
        health = maxHealth;
        speed *= characterClass.speedMultiplier();
        spellPower = characterClass.spellPowerMultiplier();
        playerX = width / 2.0;
        playerY = height / 2.0;
        for (SpellPreset preset : configuration.spells()) {
            catalog.shapes().stream().filter(shape -> shape.id().equals(preset.shapeId())).findFirst()
                    .ifPresent(shape -> spells.add(new ActiveSpell(preset, shape)));
        }
    }

    public void update(double dt, boolean up, boolean down, boolean left, boolean right, int width, int height) {
        if (finished || levelUpPending || catalog.worlds().isEmpty()) return;
        advanceSpellEffects(dt);
        damageCooldown = Math.max(0, damageCooldown - dt);
        spellFlashTimer = Math.max(0, spellFlashTimer - dt);
        playerDamageFlashTimer = Math.max(0, playerDamageFlashTimer - dt);
        lastDamageMessageTimer = Math.max(0, lastDamageMessageTimer - dt);
        spawnGraceTimer = Math.max(0, spawnGraceTimer - dt);

        double dx = (right ? 1 : 0) - (left ? 1 : 0);
        double dy = (down ? 1 : 0) - (up ? 1 : 0);
        double length = Math.hypot(dx, dy);
        if (length > 0) {
            playerX += dx / length * speed * dt;
            playerY += dy / length * speed * dt;
        }
        playerX = clamp(playerX, 22, width - 22);
        playerY = clamp(playerY, 62, height - 22);
        worldTimer += dt;
        spawnTimer -= dt;

        if (spawnTimer <= 0 && enemies.size() < EnemyWavePacing.MAX_ACTIVE_ENEMIES) {
            spawnRegularEnemy(width, height);
            spawnTimer = EnemyWavePacing.spawnIntervalSeconds(worldTimer, worldIndex);
        }
        WorldDefinition world = currentWorld();
        if (!bossSpawned && worldTimer >= 24) {
            spawnEnemy(findEnemy(world.bossId()), width, height);
            bossSpawned = true;
        }

        for (RunEnemy enemy : List.copyOf(enemies)) updateEnemy(enemy, dt);
        enemies.removeIf(enemy -> enemy.health() <= 0);
        tickSpells(dt);
        if (health <= 0) {
            health = 0;
            finished = true;
            victory = false;
        }
        if (bossSpawned && enemies.stream().noneMatch(e -> e.definition().role().name().equals("BOSS"))) {
            advanceWorld();
        }
    }

    private void advanceSpellEffects(double dt) {
        spellEffects.replaceAll(effect -> effect.advance(dt));
        spellEffects.removeIf(RunSpellEffect::finished);
    }

    private void updateEnemy(RunEnemy enemy, double dt) {
        double attackRange = enemy.definition().role().name().equals("BOSS") ? 210 : 270;
        EnemyIntent intent = enemy.definition().brain().decide(enemy.x(), enemy.y(), playerX, playerY, attackRange);
        double distanceToPlayer = Math.hypot(playerX - enemy.x(), playerY - enemy.y());
        double contactDistance = enemy.collisionRadius() + 13;
        boolean boss = enemy.definition().role().name().equals("BOSS");
        boolean ranged = enemy.definition().brain().id().equals("ranged");
        // Les ennemis de mêlée doivent toucher le joueur. Les attaques à distance
        // des mages et boss sont représentées par un trait visible dans l'arène.
        double attackDistance = boss ? 180 : ranged ? 255 : contactDistance;
        if (spawnGraceTimer <= 0 && intent.attack() && distanceToPlayer <= attackDistance
                && enemy.attackCooldown() <= 0 && damageCooldown <= 0) {
            health -= enemy.definition().contactDamage();
            damageCooldown = .65;
            playerDamageFlashTimer = .24;
            lastDamageSource = enemy.definition().name();
            lastDamageMessageTimer = 1.1;
            enemy.showAttackVisual();
            enemy.resetAttackCooldown();
        }
        enemy.tickCooldown(dt);
        enemy.tickAttackVisual(dt);
        enemy.move(intent.directionX() * enemy.definition().moveSpeed() * dt,
                intent.directionY() * enemy.definition().moveSpeed() * dt);
    }

    private void tickSpells(double dt) {
        for (ActiveSpell active : spells) {
            active.cooldown = Math.max(0, active.cooldown - dt);
            if (active.cooldown > 0) continue;
            RunEnemy aim = enemies.stream()
                    .filter(enemy -> Math.hypot(enemy.x() - playerX, enemy.y() - playerY) < 480)
                    .min((a, b) -> Double.compare(distance(a), distance(b)))
                    .orElse(null);
            if (aim == null) continue;
            double ax = aim.x() - playerX;
            double ay = aim.y() - playerY;
            double dist = Math.hypot(ax, ay);
            if (dist < 1) {
                ax = 1;
                ay = 0;
            } else {
                ax /= dist;
                ay /= dist;
            }
            spellEffects.add(new RunSpellEffect(active.preset, playerX, playerY, ax, ay,
                    SPELL_EFFECT_DURATION, SPELL_EFFECT_DURATION));

            double damage = 60 * spellPower / Math.sqrt(active.preset.elementIds().size());
            for (RunEnemy target : List.copyOf(enemies)) {
                if (!active.shape.hits(active.preset.points(), playerX, playerY,
                        target.x(), target.y(), ax, ay)) continue;
                double before = target.health();
                target.damage(damage);
                spellFlashX = target.x();
                spellFlashY = target.y();
                spellFlashTimer = .15;
                if (before > 0 && target.health() <= 0) awardExperience(target);
            }
            active.cooldown = active.preset.cooldownSeconds();
        }
    }

    private double distance(RunEnemy enemy) { return Math.hypot(enemy.x() - playerX, enemy.y() - playerY); }

    private void awardExperience(RunEnemy enemy) {
        experience += enemy.definition().xpReward();
        if (experience >= nextLevelExperience && !levelUpPending) {
            experience -= nextLevelExperience;
            level++;
            nextLevelExperience = level * 12;
            levelUpPending = true;
        }
    }

    private void spawnRegularEnemy(int width, int height) {
        List<String> ids = currentWorld().enemyIds();
        if (ids.isEmpty()) return;
        spawnEnemy(findEnemy(ids.get(random.nextInt(ids.size()))), width, height);
    }

    private void spawnEnemy(EnemyDefinition definition, int width, int height) {
        if (definition == null) return;
        int side = random.nextInt(4);
        double x = side == 0 ? -12 : side == 1 ? width + 12 : random.nextDouble() * width;
        double y = side == 2 ? -12 : side == 3 ? height + 12 : 60 + random.nextDouble() * Math.max(1, height - 60);
        enemies.add(new RunEnemy(definition, x, y));
    }

    private EnemyDefinition findEnemy(String id) {
        return catalog.enemies().stream().filter(enemy -> enemy.id().equals(id)).findFirst().orElse(null);
    }

    private void advanceWorld() {
        if (worldIndex + 1 >= catalog.worlds().size()) {
            finished = true;
            victory = true;
            return;
        }
        worldIndex++;
        worldTimer = 0;
        spawnTimer = 1;
        bossSpawned = false;
        enemies.clear();
        health = Math.min(maxHealth, health + maxHealth * .25);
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
    public int enemyLimit() { return EnemyWavePacing.MAX_ACTIVE_ENEMIES + (bossSpawned ? 1 : 0); }
    public double enemiesPerMinute() { return EnemyWavePacing.enemiesPerMinute(worldTimer, worldIndex); }
    public List<RunSpellEffect> spellEffects() { return List.copyOf(spellEffects); }
    public List<RunSpellStatus> spellStatuses() {
        return spells.stream().map(spell -> new RunSpellStatus(spell.preset.name(), spell.preset.elementIds(),
                spell.cooldown, spell.preset.cooldownSeconds(),
                SpellGeometry.sizeLabel(spell.preset.shapeId(), spell.preset.points()))).toList();
    }
    public double playerX() { return playerX; }
    public double playerY() { return playerY; }
    public double health() { return health; }
    public double maxHealth() { return maxHealth; }
    public int level() { return level; }
    public int experience() { return experience; }
    public int nextLevelExperience() { return nextLevelExperience; }
    public double spellFlashTimer() { return spellFlashTimer; }
    public double spellFlashX() { return spellFlashX; }
    public double spellFlashY() { return spellFlashY; }
    public double playerDamageFlashTimer() { return playerDamageFlashTimer; }
    public double lastDamageMessageTimer() { return lastDamageMessageTimer; }
    public double spawnGraceTimer() { return spawnGraceTimer; }
    public String lastDamageSource() { return lastDamageSource; }
    public boolean levelUpPending() { return levelUpPending; }
    public boolean finished() { return finished; }
    public boolean victory() { return victory; }
    public String className() { return characterClass.name(); }

    private static final class ActiveSpell {
        private final SpellPreset preset;
        private final SpellShape shape;
        private double cooldown;
        private ActiveSpell(SpellPreset preset, SpellShape shape) {
            this.preset = preset;
            this.shape = shape;
        }
    }
}
