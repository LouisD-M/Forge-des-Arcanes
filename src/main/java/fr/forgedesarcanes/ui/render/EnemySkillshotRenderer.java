package fr.forgedesarcanes.ui.render;

import fr.forgedesarcanes.application.run.RunEnemySkillshot;
import fr.forgedesarcanes.domain.enemy.EnemySkillshotPattern;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** Affiche les zones d'impact ennemies avant qu'elles ne deviennent dangereuses. */
public final class EnemySkillshotRenderer {
    private EnemySkillshotRenderer() {}

    public static void paint(Graphics2D graphics, RunEnemySkillshot shot) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            Color base = Color.decode(shot.definition().colorHex());
            double opacity = shot.telegraphOpacity();
            int alpha = shot.impacted() ? (int) (215 * opacity) : (int) (105 + 70 * opacity);
            Color fill = withAlpha(base, alpha / 3);
            Color edge = shot.impacted() ? withAlpha(Color.WHITE, alpha) : withAlpha(base, alpha);
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (shot.definition().pattern()) {
                case LINE -> paintLine(g, shot, fill, edge);
                case CIRCLE -> paintCircle(g, shot, fill, edge);
                case CONE -> paintCone(g, shot, fill, edge);
                case CROSS -> paintCross(g, shot, fill, edge);
                case RING -> paintRing(g, shot, edge);
                case FAN -> paintFan(g, shot, fill, edge);
            }
            if (!shot.impacted()) paintCountdown(g, shot);
        } finally {
            g.dispose();
        }
    }

    private static void paintLine(Graphics2D g, RunEnemySkillshot shot, Color fill, Color edge) {
        double length = shot.sizePixels() * 3;
        int x2 = (int) (shot.originX() + shot.aimX() * length);
        int y2 = (int) (shot.originY() + shot.aimY() * length);
        g.setStroke(new BasicStroke((float) Math.max(24, shot.sizePixels() * .30),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(fill);
        g.drawLine((int) shot.originX(), (int) shot.originY(), x2, y2);
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(edge);
        g.drawLine((int) shot.originX(), (int) shot.originY(), x2, y2);
    }

    private static void paintCircle(Graphics2D g, RunEnemySkillshot shot, Color fill, Color edge) {
        int radius = (int) shot.sizePixels();
        int x = (int) shot.targetX() - radius;
        int y = (int) shot.targetY() - radius;
        g.setColor(fill);
        g.fillOval(x, y, radius * 2, radius * 2);
        g.setStroke(new BasicStroke(3f));
        g.setColor(edge);
        g.drawOval(x, y, radius * 2, radius * 2);
    }

    private static void paintCone(Graphics2D g, RunEnemySkillshot shot, Color fill, Color edge) {
        double range = shot.sizePixels() * 2.6;
        double halfAngle = .52;
        Polygon cone = new Polygon();
        cone.addPoint((int) shot.originX(), (int) shot.originY());
        cone.addPoint((int) (shot.originX() + Math.cos(angle(shot) - halfAngle) * range),
                (int) (shot.originY() + Math.sin(angle(shot) - halfAngle) * range));
        cone.addPoint((int) (shot.originX() + Math.cos(angle(shot) + halfAngle) * range),
                (int) (shot.originY() + Math.sin(angle(shot) + halfAngle) * range));
        g.setColor(fill);
        g.fillPolygon(cone);
        g.setColor(edge);
        g.drawPolygon(cone);
    }

    private static void paintCross(Graphics2D g, RunEnemySkillshot shot, Color fill, Color edge) {
        int reach = (int) (shot.sizePixels() * 1.35);
        int width = (int) Math.max(18, shot.sizePixels() * .32);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
        g.setColor(fill);
        g.drawLine((int) shot.targetX() - reach, (int) shot.targetY(),
                (int) shot.targetX() + reach, (int) shot.targetY());
        g.drawLine((int) shot.targetX(), (int) shot.targetY() - reach,
                (int) shot.targetX(), (int) shot.targetY() + reach);
        g.setStroke(new BasicStroke(2f));
        g.setColor(edge);
        g.drawLine((int) shot.targetX() - reach, (int) shot.targetY(),
                (int) shot.targetX() + reach, (int) shot.targetY());
        g.drawLine((int) shot.targetX(), (int) shot.targetY() - reach,
                (int) shot.targetX(), (int) shot.targetY() + reach);
    }

    private static void paintRing(Graphics2D g, RunEnemySkillshot shot, Color edge) {
        int radius = (int) shot.sizePixels();
        int width = (int) Math.max(20, shot.sizePixels() * .32);
        g.setStroke(new BasicStroke(width));
        g.setColor(withAlpha(edge, 75));
        g.drawOval((int) shot.targetX() - radius, (int) shot.targetY() - radius, radius * 2, radius * 2);
        g.setStroke(new BasicStroke(3f));
        g.setColor(edge);
        g.drawOval((int) shot.targetX() - radius, (int) shot.targetY() - radius, radius * 2, radius * 2);
    }

    private static void paintFan(Graphics2D g, RunEnemySkillshot shot, Color fill, Color edge) {
        double length = shot.sizePixels() * 2.8;
        int width = (int) Math.max(20, shot.sizePixels() * .26);
        for (double offset : new double[]{-.34, 0, .34}) {
            double angle = angle(shot) + offset;
            int x2 = (int) (shot.originX() + Math.cos(angle) * length);
            int y2 = (int) (shot.originY() + Math.sin(angle) * length);
            g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(fill);
            g.drawLine((int) shot.originX(), (int) shot.originY(), x2, y2);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(edge);
            g.drawLine((int) shot.originX(), (int) shot.originY(), x2, y2);
        }
    }

    private static void paintCountdown(Graphics2D g, RunEnemySkillshot shot) {
        String text = shot.definition().name() + "  " + String.format("%.1f s", shot.windupRemainingSeconds());
        g.setFont(g.getFont().deriveFont(java.awt.Font.BOLD, 11f));
        int width = g.getFontMetrics().stringWidth(text) + 10;
        int x = (int) shot.targetX() - width / 2;
        int y = Math.max(82, (int) shot.targetY() - 13);
        g.setColor(new Color(8, 10, 16, 215));
        g.fillRoundRect(x, y - 11, width, 16, 6, 6);
        g.setColor(Color.WHITE);
        g.drawString(text, x + 5, y);
    }

    private static double angle(RunEnemySkillshot shot) {
        return Math.atan2(shot.aimY(), shot.aimX());
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alpha)));
    }
}
