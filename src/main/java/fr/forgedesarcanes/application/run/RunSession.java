package fr.forgedesarcanes.application.run;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.domain.character.CharacterClassDefinition;
import fr.forgedesarcanes.domain.enemy.EnemyDefinition;
import fr.forgedesarcanes.domain.enemy.EnemyIntent;
import fr.forgedesarcanes.domain.enemy.EnemySkillshotDefinition;
import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.domain.spell.SpellCombo;
import fr.forgedesarcanes.domain.spell.SpellImpact;
import fr.forgedesarcanes.domain.spell.SpellPreset;
import fr.forgedesarcanes.domain.spell.SpellGeometry;
import fr.forgedesarcanes.domain.spell.SpellShape;
import fr.forgedesarcanes.domain.world.WorldDefinition;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class RunSession {
    private static final int MAX_ACTIVE_ENEMY_SKILLSHOTS = 8;

    private final GameCatalog catalog;
    private final CharacterClassDefinition characterClass;
    private final List<ActiveSpell> spells = new ArrayList<>();
    private final List<ActiveSpellEffect> spellEffects = new ArrayList<>();
    private final Random random = new Random();
    private final List<RunEnemy> enemies = new ArrayList<>();
    private final List<RunEnemySkillshot> enemySkillshots = new ArrayList<>();
    private int worldIndex, level = 1, experience, nextLevelExperience = 12;
    private double playerX, playerY, health = 100, maxHealth = 100, speed = 230, spellPower = 1;
    private int arenaWidth = 1024, arenaHeight = 700;
    private double spawnTimer, worldTimer, damageCooldown, spellFlashTimer, spellFlashX, spellFlashY;
    private double playerDamageFlashTimer;
    private double lastDamageMessageTimer;
    private double spawnGraceTimer = 3.0;
    private String lastDamageSource = "";
    private boolean bossSpawned, levelUpPending, finished, victory;

    public RunSession(GameCatalog catalog, RunConfiguration configuration, int width, int height) {
        this.catalog = catalog;
        this.characterClass = configuration.characterClass();
        this.arenaWidth = width;
        this.arenaHeight = height;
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
        arenaWidth = width;
        arenaHeight = height;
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
        advanceSpellEffects(dt);
        advanceEnemySkillshots(dt);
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
        for (ActiveSpellEffect active : List.copyOf(spellEffects)) {
            for (RunEnemy target : active.effect.advance(dt, playerX, playerY, List.copyOf(enemies))) {
                applySpellHit(active, target);
            }
        }
        spellEffects.removeIf(active -> active.effect.finished());
    }

    private void updateEnemy(RunEnemy enemy, double dt) {
        double healthBeforeEffects = enemy.health();
        enemy.tickStatuses(dt);
        if (healthBeforeEffects > 0 && enemy.health() <= 0) awardExperience(enemy);
        if (enemy.health() <= 0) return;

        double attackRange = enemy.definition().role().name().equals("BOSS") ? 240 : 300;
        EnemyIntent intent = enemy.definition().brain().decide(enemy.x(), enemy.y(), playerX, playerY, attackRange);
        if (enemy.hasStatus(EnemyStatusType.STUN)) {
            enemy.tickCooldown(dt);
            enemy.tickAttackVisual(dt);
            return;
        }

        double distanceToPlayer = Math.hypot(playerX - enemy.x(), playerY - enemy.y());
        double contactDistance = enemy.collisionRadius() + 13;
        boolean boss = enemy.definition().role().name().equals("BOSS");
        boolean ranged = enemy.definition().brain().id().equals("ranged");
        boolean canAttack = spawnGraceTimer <= 0 && intent.attack() && enemy.attackCooldown() <= 0;

        if (canAttack && !boss && !ranged && distanceToPlayer <= contactDistance) {
            takeDamage(enemy.definition().contactDamage(), enemy.definition().name());
            enemy.resetAttackCooldown(1.35);
        } else if (canAttack && distanceToPlayer > contactDistance
                && enemySkillshots.size() < MAX_ACTIVE_ENEMY_SKILLSHOTS
                && !catalog.enemySkillshots().isEmpty()) {
            launchEnemySkillshot(enemy);
        }

        enemy.tickCooldown(dt);
        enemy.tickAttackVisual(dt);
        double movement = enemy.movementMultiplier();
        enemy.move(intent.directionX() * enemy.definition().moveSpeed() * movement * dt,
                intent.directionY() * enemy.definition().moveSpeed() * movement * dt);
    }

    private void launchEnemySkillshot(RunEnemy enemy) {
        List<EnemySkillshotDefinition> definitions = catalog.enemySkillshots();
        EnemySkillshotDefinition definition = definitions.get(random.nextInt(definitions.size()));
        double dx = playerX - enemy.x();
        double dy = playerY - enemy.y();
        double distance = Math.max(.001, Math.hypot(dx, dy));
        double sizeScale = .7 + random.nextDouble() * .8;
        enemySkillshots.add(new RunEnemySkillshot(definition, enemy.x(), enemy.y(),
                playerX, playerY, dx / distance, dy / distance, sizeScale));
        enemy.resetAttackCooldown(definition.cooldownSeconds() + random.nextDouble() * .8);
    }

    private void advanceEnemySkillshots(double dt) {
        for (RunEnemySkillshot shot : List.copyOf(enemySkillshots)) {
            if (shot.advance(dt) && shot.hits(playerX, playerY)) {
                takeDamage(shot.definition().damage(), shot.definition().name());
            }
        }
        enemySkillshots.removeIf(RunEnemySkillshot::finished);
    }

    private void takeDamage(double damage, String source) {
        if (spawnGraceTimer > 0 || damageCooldown > 0) return;
        health -= damage;
        damageCooldown = .65;
        playerDamageFlashTimer = .24;
        lastDamageSource = source;
        lastDamageMessageTimer = 1.1;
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
            double damage = 60 * spellPower / Math.sqrt(active.preset.elementIds().size());
            RunSpellEffect effect = new RunSpellEffect(active.preset, active.shape, playerX, playerY,
                    aim.x(), aim.y(), arenaWidth, arenaHeight, damage);
            spellEffects.add(new ActiveSpellEffect(effect, new SpellCastLedger()));
            active.cooldown = active.preset.cooldownSeconds();
        }
    }

    private void applySpellHit(ActiveSpellEffect active, RunEnemy target) {
        double damage = active.effect.damagePerHit();
        dealDamage(target, damage);
        Set<String> selectedElements = Set.copyOf(active.effect.preset().elementIds());
        RunSpellImpact impact = new RunSpellImpact(target, damage, selectedElements, active.ledger);
        for (String elementId : active.effect.preset().elementIds()) {
            catalog.elements().stream().filter(element -> element.id().equals(elementId)).findFirst()
                    .ifPresent(element -> element.onHit(impact));
        }
        for (SpellCombo combo : catalog.combos()) {
            if (selectedElements.containsAll(combo.requiredElementIds())) combo.apply(impact);
        }
        spellFlashX = target.x();
        spellFlashY = target.y();
        spellFlashTimer = .15;
    }

    private void dealDamage(RunEnemy target, double amount) {
        if (target.health() <= 0) return;
        double before = target.health();
        target.damage(amount);
        if (before > 0 && target.health() <= 0) awardExperience(target);
    }

    private final class RunSpellImpact implements SpellImpact {
        private final RunEnemy target;
        private final double damage;
        private final Set<String> elements;
        private final SpellCastLedger ledger;

        private RunSpellImpact(RunEnemy target, double damage, Set<String> elements, SpellCastLedger ledger) {
            this.target = target;
            this.damage = damage;
            this.elements = elements;
            this.ledger = ledger;
        }

        @Override public double baseDamage() { return damage; }
        @Override public Set<String> elementIds() { return elements; }
        @Override public boolean hasStatus(EnemyStatusType status) { return target.hasStatus(status); }
        @Override public double statusMagnitude(EnemyStatusType status) { return target.statusMagnitude(status); }
        @Override public void applyStatus(EnemyStatusType status, double magnitude, double durationSeconds) {
            target.applyStatus(status, magnitude, durationSeconds);
        }
        @Override public void consumeStatus(EnemyStatusType status) { target.consumeStatus(status); }
        @Override public void bonusDamage(double amount) { dealDamage(target, amount); }

        @Override public void chainDamage(double amount, int maxTargets, double radius) {
            int targetLimit = Math.min(maxTargets, 3 - ledger.chainTargets.size());
            if (targetLimit <= 0) return;
            List<RunEnemy> chained = enemies.stream()
                    .filter(candidate -> candidate != target && candidate.health() > 0)
                    .filter(candidate -> !ledger.chainTargets.contains(candidate))
                    .filter(candidate -> Math.hypot(candidate.x() - target.x(), candidate.y() - target.y()) <= radius)
                    .sorted((a,b) -> Double.compare(
                            Math.hypot(a.x() - target.x(), a.y() - target.y()),
                            Math.hypot(b.x() - target.x(), b.y() - target.y())))
                    .limit(targetLimit).toList();
            for (RunEnemy candidate : chained) {
                ledger.chainTargets.add(candidate);
                dealDamage(candidate, amount);
            }
        }

        @Override public void spreadStatus(EnemyStatusType status, double magnitude,
                                           double durationSeconds, double radius, int maxTargets) {
            int targetLimit = Math.min(maxTargets, 3 - ledger.spreadTargets.size());
            if (targetLimit <= 0) return;
            List<RunEnemy> nearby = enemies.stream()
                    .filter(candidate -> candidate != target && candidate.health() > 0)
                    .filter(candidate -> !ledger.spreadTargets.contains(candidate))
                    .filter(candidate -> Math.hypot(candidate.x() - target.x(), candidate.y() - target.y()) <= radius)
                    .sorted((a,b) -> Double.compare(
                            Math.hypot(a.x() - target.x(), a.y() - target.y()),
                            Math.hypot(b.x() - target.x(), b.y() - target.y())))
                    .limit(targetLimit).toList();
            for (RunEnemy candidate : nearby) {
                ledger.spreadTargets.add(candidate);
                candidate.applyStatus(status, magnitude, durationSeconds);
            }
        }

        @Override public void knockback(double distance) {
            double dx = target.x() - playerX;
            double dy = target.y() - playerY;
            double length = Math.hypot(dx, dy);
            if (length < .001) return;
            target.move(dx / length * distance, dy / length * distance);
        }

        @Override public void healPlayer(double amount) {
            double allowed = Math.min(amount, Math.max(0, damage * .3 - ledger.healingGranted));
            if (allowed <= 0) return;
            health = Math.min(maxHealth, health + allowed);
            ledger.healingGranted += allowed;
        }
    }

    private static final class SpellCastLedger {
        private final Set<RunEnemy> chainTargets = new HashSet<>();
        private final Set<RunEnemy> spreadTargets = new HashSet<>();
        private double healingGranted;
        private SpellCastLedger() { }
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
        enemySkillshots.clear();
        spellEffects.clear();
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
    public List<RunEnemySkillshot> enemySkillshots() { return List.copyOf(enemySkillshots); }
    public int enemyLimit() { return EnemyWavePacing.MAX_ACTIVE_ENEMIES + (bossSpawned ? 1 : 0); }
    public double enemiesPerMinute() { return EnemyWavePacing.enemiesPerMinute(worldTimer, worldIndex); }
    public List<RunSpellEffect> spellEffects() { return spellEffects.stream().map(active -> active.effect).toList(); }
    public List<RunSpellStatus> spellStatuses() {
        return spells.stream().map(spell -> new RunSpellStatus(spell.preset.name(), spell.preset.elementIds(),
                spell.cooldown, spell.preset.cooldownSeconds(),
                SpellGeometry.sizeLabel(spell.preset.shapeId(), spell.preset.points()),
                spell.preset.behavior().label())).toList();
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

    private static final class ActiveSpellEffect {
        private final RunSpellEffect effect;
        private final SpellCastLedger ledger;
        private ActiveSpellEffect(RunSpellEffect effect, SpellCastLedger ledger) {
            this.effect = effect;
            this.ledger = ledger;
        }
    }
}
