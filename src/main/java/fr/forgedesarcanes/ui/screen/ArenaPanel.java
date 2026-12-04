package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.application.run.RunConfiguration;
import fr.forgedesarcanes.application.run.RunEnemy;
import fr.forgedesarcanes.application.run.RunSession;
import fr.forgedesarcanes.application.run.RunSpellStatus;
import fr.forgedesarcanes.domain.enemy.EnemyRole;
import fr.forgedesarcanes.domain.enemy.EnemyStatusType;
import fr.forgedesarcanes.ui.Theme;
import fr.forgedesarcanes.ui.render.SpellEffectRenderer;
import fr.forgedesarcanes.ui.render.SpellElementPalette;
import fr.forgedesarcanes.ui.render.PlayerSkinRenderer;
import java.awt.image.BufferedImage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ArenaPanel extends JPanel {
    private final RunSession session;
    private final BufferedImage customPlayerSkin;
    private final Runnable exit;
    private final Set<Integer> pressed = new HashSet<>();
    private final Timer timer;
    private long previousTick;
    private boolean resultShown;

    public ArenaPanel(GameCatalog catalog, RunConfiguration configuration, Runnable exit) {
        this.session = new RunSession(catalog, configuration, 1024, 700);
        this.customPlayerSkin = PlayerSkinRenderer.toImage(configuration.playerSkin());
        this.exit = exit;
        setFocusable(true);
        setBackground(Theme.BACKGROUND);
        bindMovementKey(KeyEvent.VK_W, "W");
        bindMovementKey(KeyEvent.VK_UP, "UP");
        bindMovementKey(KeyEvent.VK_S, "S");
        bindMovementKey(KeyEvent.VK_DOWN, "DOWN");
        bindMovementKey(KeyEvent.VK_A, "A");
        bindMovementKey(KeyEvent.VK_LEFT, "LEFT");
        bindMovementKey(KeyEvent.VK_D, "D");
        bindMovementKey(KeyEvent.VK_RIGHT, "RIGHT");
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent event) { requestFocusInWindow(); }
        });
        timer = new Timer(16, event -> tick());
    }

    public void start() {
        previousTick = System.nanoTime();
        timer.start();
        SwingUtilities.invokeLater(() -> {
            if (isShowing()) requestFocusInWindow();
        });
    }

    public void stop() { timer.stop(); }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - previousTick) / 1_000_000_000.0);
        previousTick = now;
        session.update(dt, key(KeyEvent.VK_W, KeyEvent.VK_UP), key(KeyEvent.VK_S, KeyEvent.VK_DOWN),
                key(KeyEvent.VK_A, KeyEvent.VK_LEFT), key(KeyEvent.VK_D, KeyEvent.VK_RIGHT),
                getWidth(), getHeight());
        if (session.levelUpPending()) {
            timer.stop();
            Object[] choices = {"Renforcer les sorts", "Augmenter la santé", "Accélérer"};
            int selected = JOptionPane.showOptionDialog(this, "Niveau " + session.level() + " atteint !",
                    "Amélioration", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, choices, choices[0]);
            session.applyUpgrade(selected);
            pressed.clear();
            previousTick = System.nanoTime();
            timer.start();
        }
        if (session.finished() && !resultShown) {
            resultShown = true;
            timer.stop();
            String message = session.victory() ? "Les trois boss sont vaincus !" : "Tu as été submergé.";
            JOptionPane.showMessageDialog(this, message, session.victory() ? "Victoire" : "Fin de run",
                    JOptionPane.INFORMATION_MESSAGE);
            exit.run();
        }
        repaint();
    }

    private void bindMovementKey(int keyCode, String keyName) {
        String pressedAction = "press-" + keyCode;
        String releasedAction = "release-" + keyCode;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("pressed " + keyName), pressedAction);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released " + keyName), releasedAction);
        getActionMap().put(pressedAction, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { pressed.add(keyCode); }
        });
        getActionMap().put(releasedAction, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { pressed.remove(keyCode); }
        });
    }

    private boolean key(int a, int b) { return pressed.contains(a) || pressed.contains(b); }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color worldColor = Color.decode(session.currentWorld().backgroundHex());
        g.setColor(worldColor);
        g.fillRect(0, 0, getWidth(), getHeight());
        paintGrid(g);
        for (RunEnemy enemy : session.enemies()) paintEnemy(g, enemy);
        paintPlayer(g);
        for (var effect : session.spellEffects()) SpellEffectRenderer.paint(g, effect);
        for (RunEnemy enemy : session.enemies()) paintEnemyAttack(g, enemy);
        paintDamageFeedback(g);
        paintHud(g);
        paintSpellLegend(g);
        if (session.levelUpPending()) paintLevelOverlay(g);
        g.dispose();
    }

    private void paintGrid(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 20));
        for (int x = 0; x < getWidth(); x += 48) g.drawLine(x, 54, x, getHeight());
        for (int y = 54; y < getHeight(); y += 48) g.drawLine(0, y, getWidth(), y);
    }

    private void paintHud(Graphics2D g) {
        g.setColor(new Color(12, 16, 25, 238));
        g.fillRect(0, 0, getWidth(), 54);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.setColor(Color.WHITE);
        g.drawString(session.currentWorld().name() + "  •  " + session.className(), 18, 22);
        g.drawString("Niveau " + session.level() + "  •  XP " + session.experience()
                + "/" + session.nextLevelExperience(), 18, 43);

        int enemyCount = session.enemies().size();
        int counterX = getWidth() - 465;
        g.setColor(new Color(28, 35, 51));
        g.fillRoundRect(counterX, 8, 220, 38, 10, 10);
        g.setColor(enemyCount >= 28 ? new Color(255, 115, 115) : new Color(255, 235, 160));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString(String.format("ENNEMIS  %d/%d  •  %.0f/min",
                enemyCount, session.enemyLimit(), session.enemiesPerMinute()), counterX + 10, 33);

        int barX = getWidth() - 230;
        g.setColor(new Color(90, 45, 50));
        g.fillRoundRect(barX, 17, 200, 17, 8, 8);
        g.setColor(new Color(231, 84, 99));
        g.fillRoundRect(barX, 17, (int) (200 * Math.max(0, session.health() / session.maxHealth())), 17, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.drawString("VIE " + (int) session.health() + "/" + (int) session.maxHealth(), barX + 4, 48);

        g.setColor(new Color(255, 255, 255, 185));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        if (session.spawnGraceTimer() > 0) {
            g.setColor(new Color(255, 232, 150));
            g.drawString(String.format("Protection de départ %.0f s", Math.ceil(session.spawnGraceTimer())),
                    getWidth() / 2 - 78, 42);
        }
        g.drawString("Déplacement : WASD ou flèches", 18, getHeight() - 10);
    }

    private void paintEnemyAttack(Graphics2D g, RunEnemy enemy) {
        double remaining = enemy.attackVisualTimer();
        if (remaining <= 0) return;
        int alpha = (int) (215 * Math.min(1, remaining / .24));
        boolean boss = enemy.definition().role() == EnemyRole.BOSS;
        Color beam = boss ? new Color(255, 86, 75) : new Color(200, 125, 255);
        g.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(beam.getRed(), beam.getGreen(), beam.getBlue(), alpha / 3));
        g.drawLine((int) enemy.x(), (int) enemy.y(), (int) session.playerX(), (int) session.playerY());
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(beam.getRed(), beam.getGreen(), beam.getBlue(), alpha));
        g.drawLine((int) enemy.x(), (int) enemy.y(), (int) session.playerX(), (int) session.playerY());
    }

    private void paintEnemy(Graphics2D g, RunEnemy enemy) {
        boolean boss = enemy.definition().role() == EnemyRole.BOSS;
        boolean elite = enemy.definition().role() == EnemyRole.ELITE;
        int size = boss ? 52 : elite ? 34 : 24;
        int x = (int) enemy.x();
        int y = (int) enemy.y();
        int left = x - size / 2;
        int top = y - size / 2;

        g.setColor(new Color(0, 0, 0, 85));
        g.fillOval(left - 3, top - 1, size + 6, size + 6);
        g.setColor(Color.decode(enemy.definition().colorHex()));
        g.fillOval(left, top, size, size);
        g.setStroke(new BasicStroke(boss ? 3f : 2f));
        g.setColor(new Color(255, 255, 255, 230));
        g.drawOval(left, top, size, size);
        paintEnemyStatuses(g, enemy, x, y, size);

        int barWidth = size + 8;
        int barX = x - barWidth / 2;
        int barY = top - 9;
        g.setColor(new Color(18, 18, 25, 230));
        g.fillRoundRect(barX, barY, barWidth, 6, 4, 4);
        g.setColor(new Color(255, 75, 88));
        g.fillRoundRect(barX, barY,
                (int) (barWidth * Math.max(0, enemy.health() / enemy.maxHealth())), 6, 4, 4);

        if (boss || elite) {
            g.setFont(new Font("SansSerif", Font.BOLD, boss ? 13 : 11));
            String name = enemy.definition().name();
            int textWidth = g.getFontMetrics().stringWidth(name);
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRoundRect(x - textWidth / 2 - 5, barY - 19, textWidth + 10, 16, 6, 6);
            g.setColor(Color.WHITE);
            g.drawString(name, x - textWidth / 2, barY - 7);
        }
    }

    private void paintEnemyStatuses(Graphics2D g, RunEnemy enemy, int x, int y, int size) {
        int ring = 0;
        for (EnemyStatusType status : enemy.statuses()) {
            Color color = switch (status) {
                case BURN -> new Color(255, 170, 45);
                case SLOW -> new Color(240, 250, 255);
                case STUN -> new Color(255, 242, 120);
                case SOAKED -> new Color(70, 170, 255);
                case POISON -> new Color(150, 235, 65);
                case MARKED -> new Color(255, 235, 130);
            };
            int pad = 4 + ring++ * 5;
            g.setStroke(new BasicStroke(3f));
            g.setColor(color);
            g.drawOval(x - size / 2 - pad, y - size / 2 - pad, size + pad * 2, size + pad * 2);
        }
    }

    private void paintPlayer(Graphics2D g) {
        int x = (int) session.playerX();
        int y = (int) session.playerY();
        g.setColor(new Color(103, 232, 185, 65));
        g.fillOval(x - 27, y - 27, 54, 54);
        if (session.playerDamageFlashTimer() > 0) {
            g.setColor(new Color(255, 75, 80, 175));
            g.setStroke(new BasicStroke(4f));
            g.drawOval(x - 19, y - 19, 38, 38);
        }
        if (customPlayerSkin == null) {
            g.setColor(Theme.ACCENT);
            g.fillOval(x - 13, y - 13, 26, 26);
            g.setStroke(new BasicStroke(2f));
            g.setColor(Color.WHITE);
            g.drawOval(x - 13, y - 13, 26, 26);
        } else {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(customPlayerSkin, x - 16, y - 16, 32, 32, null);
        }
    }

    private void paintSpellLegend(Graphics2D g) {
        List<RunSpellStatus> spells = session.spellStatuses();
        int barY = getHeight() - 46;
        g.setColor(new Color(12, 16, 25, 228));
        g.fillRect(0, barY, getWidth(), 46);
        int x = 18;
        for (RunSpellStatus spell : spells) {
            String title = spell.name() + " · " + spell.sizeLabel()
                    + " · " + String.format("%.1fs", spell.cooldownRemainingSeconds());
            title = fitText(g, title, 260);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.setColor(Color.WHITE);
            g.drawString(title, x, barY + 17);
            x += g.getFontMetrics().stringWidth(title) + 10;
            for (String elementId : spell.elementIds()) {
                Color color = SpellElementPalette.colorFor(elementId);
                g.setColor(color);
                g.fillOval(x, barY + 8, 12, 12);
                g.setColor(new Color(0, 0, 0, 180));
                g.drawOval(x, barY + 8, 12, 12);
                x += 17;
            }
            int width = Math.max(60, Math.min(170, spell.name().length() * 8));
            double progress = spell.cooldownDurationSeconds() <= 0 ? 1
                    : 1 - spell.cooldownRemainingSeconds() / spell.cooldownDurationSeconds();
            int barWidth = (int) (width * Math.max(0, Math.min(1, progress)));
            g.setColor(new Color(55, 63, 78));
            g.fillRoundRect(x, barY + 29, width, 5, 4, 4);
            Color barColor = spell.elementIds().isEmpty() ? Theme.ACCENT
                    : SpellElementPalette.colorFor(spell.elementIds().getFirst());
            g.setColor(barColor);
            g.fillRoundRect(x, barY + 29, barWidth, 5, 4, 4);
            x += width + 22;
        }
        g.setColor(new Color(255, 255, 255, 185));
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("Déplacement : WASD ou flèches", Math.max(x + 10, getWidth() - 210), barY + 28);
    }

    private void paintDamageFeedback(Graphics2D g) {
        double timer = session.playerDamageFlashTimer();
        if (timer > 0) {
            int alpha = (int) (70 * Math.min(1, timer / .24));
            g.setColor(new Color(255, 35, 45, alpha));
            g.fillRect(0, 54, getWidth(), getHeight() - 54);
        }
        if (session.lastDamageMessageTimer() > 0) {
            String message = "TOUCHÉ PAR : " + session.lastDamageSource();
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            FontMetrics metrics = g.getFontMetrics();
            int width = metrics.stringWidth(message) + 28;
            int x = (getWidth() - width) / 2;
            g.setColor(new Color(22, 12, 18, 220));
            g.fillRoundRect(x, 68, width, 34, 10, 10);
            g.setColor(new Color(255, 155, 155));
            g.drawString(message, x + 14, 91);
        }
    }

    private String fitText(Graphics2D g, String text, int maxWidth) {
        FontMetrics metrics = g.getFontMetrics();
        if (metrics.stringWidth(text) <= maxWidth) return text;
        String shortened = text;
        while (!shortened.isEmpty() && metrics.stringWidth(shortened + "…") > maxWidth) {
            shortened = shortened.substring(0, shortened.length() - 1);
        }
        return shortened + "…";
    }

    private void paintLevelOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 54, getWidth(), getHeight() - 54);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 30));
        g.drawString("Niveau supérieur ! Choisis une amélioration.", 190, getHeight() / 2);
    }
}
