package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.application.run.RunConfiguration;
import fr.forgedesarcanes.application.run.RunEnemy;
import fr.forgedesarcanes.application.run.RunSession;
import fr.forgedesarcanes.domain.enemy.EnemyRole;
import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

public final class ArenaPanel extends JPanel {
    private final RunSession session;
    private final Runnable exit;
    private final Set<Integer> pressed = new HashSet<>();
    private final Timer timer;
    private long previousTick;
    private boolean resultShown;

    public ArenaPanel(GameCatalog catalog, RunConfiguration configuration, Runnable exit) {
        this.session = new RunSession(catalog, configuration, 1024, 700);
        this.exit = exit;
        setFocusable(true);
        setBackground(Theme.BACKGROUND);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { pressed.add(e.getKeyCode()); }
            @Override public void keyReleased(KeyEvent e) { pressed.remove(e.getKeyCode()); }
        });
        timer = new Timer(16, event -> tick());
    }

    public void start() {
        previousTick = System.nanoTime();
        timer.start();
        requestFocusInWindow();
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

    private boolean key(int a, int b) { return pressed.contains(a) || pressed.contains(b); }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color worldColor = Color.decode(session.currentWorld().backgroundHex());
        g.setColor(worldColor);
        g.fillRect(0, 0, getWidth(), getHeight());
        paintGrid(g);
        paintHud(g);
        for (RunEnemy enemy : session.enemies()) paintEnemy(g, enemy);
        paintPlayer(g);
        if (session.spellFlashTimer() > 0) {
            g.setColor(new Color(255, 230, 150, 210));
            g.fillOval((int) session.spellFlashX() - 13, (int) session.spellFlashY() - 13, 26, 26);
        }
        if (session.levelUpPending()) paintLevelOverlay(g);
        g.dispose();
    }

    private void paintGrid(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 12));
        for (int x = 0; x < getWidth(); x += 48) g.drawLine(x, 54, x, getHeight());
        for (int y = 54; y < getHeight(); y += 48) g.drawLine(0, y, getWidth(), y);
    }

    private void paintHud(Graphics2D g) {
        g.setColor(new Color(12, 16, 25, 230));
        g.fillRect(0, 0, getWidth(), 54);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.setColor(Color.WHITE);
        g.drawString(session.currentWorld().name() + "  •  " + session.className(), 18, 22);
        g.drawString("Niveau " + session.level() + "  •  XP " + session.experience() + "/" + session.nextLevelExperience(), 18, 43);
        int barX = getWidth() - 230;
        g.setColor(new Color(90, 45, 50)); g.fillRoundRect(barX, 17, 200, 17, 8, 8);
        g.setColor(new Color(231, 84, 99));
        g.fillRoundRect(barX, 17, (int) (200 * Math.max(0, session.health() / session.maxHealth())), 17, 8, 8);
        g.setColor(Color.WHITE); g.drawString("Vie " + (int) session.health() + "/" + (int) session.maxHealth(), barX, 48);
        g.setColor(new Color(255,255,255,170));
        g.drawString("WASD / flèches pour bouger • magie automatique", 18, getHeight() - 14);
    }

    private void paintEnemy(Graphics2D g, RunEnemy enemy) {
        boolean boss = enemy.definition().role() == EnemyRole.BOSS;
        int size = boss ? 46 : enemy.definition().role() == EnemyRole.ELITE ? 28 : 20;
        g.setColor(Color.decode(enemy.definition().colorHex()));
        g.fillOval((int) enemy.x() - size / 2, (int) enemy.y() - size / 2, size, size);
        g.setColor(new Color(0,0,0,140));
        g.fillRect((int) enemy.x() - size / 2, (int) enemy.y() - size / 2 - 8, size, 4);
        g.setColor(new Color(255,88,88));
        g.fillRect((int) enemy.x() - size / 2, (int) enemy.y() - size / 2 - 8,
                (int) (size * Math.max(0, enemy.health() / enemy.maxHealth())), 4);
        if (boss) {
            g.setColor(Color.WHITE); g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString(enemy.definition().name(), (int) enemy.x() - 42, (int) enemy.y() - 30);
        }
    }

    private void paintPlayer(Graphics2D g) {
        int x = (int) session.playerX(), y = (int) session.playerY();
        g.setColor(new Color(103, 232, 185, 60)); g.fillOval(x - 24, y - 24, 48, 48);
        g.setColor(Theme.ACCENT); g.fillOval(x - 13, y - 13, 26, 26);
        g.setColor(Color.WHITE); g.drawOval(x - 13, y - 13, 26, 26);
    }

    private void paintLevelOverlay(Graphics2D g) {
        g.setColor(new Color(0,0,0,150)); g.fillRect(0, 54, getWidth(), getHeight() - 54);
        g.setColor(Color.WHITE); g.setFont(new Font("SansSerif", Font.BOLD, 30));
        g.drawString("Niveau supérieur ! Choisis une amélioration.", 190, getHeight() / 2);
    }
}
