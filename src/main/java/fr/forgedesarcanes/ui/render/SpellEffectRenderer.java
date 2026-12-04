package fr.forgedesarcanes.ui.render;

import fr.forgedesarcanes.application.run.RunSpellEffect;
import fr.forgedesarcanes.domain.spell.SpellPoint;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.List;

/** Dessine la zone réellement touchée par chaque sort lancé. */
public final class SpellEffectRenderer {
    private SpellEffectRenderer() {}

    public static void paint(Graphics2D graphics, RunSpellEffect effect) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            List<String> elements = effect.preset().elementIds();
            double opacity = Math.max(0, Math.min(1, effect.opacity()));
            switch (effect.preset().shapeId()) {
                case "line" -> paintLine(g, effect, elements, opacity);
                case "circle" -> paintCircle(g, effect, elements, opacity);
                case "freeform" -> paintFreeform(g, effect, elements, opacity);
                default -> paintFallback(g, effect, elements, opacity);
            }
        } finally {
            g.dispose();
        }
    }

    private static void paintLine(Graphics2D g, RunSpellEffect effect, List<String> elements, double opacity) {
        double extent = effect.preset().points().stream()
                .mapToDouble(p -> Math.hypot(p.x() - .5, p.y() - .5)).max().orElse(.22);
        double range = Math.max(100, extent * 620);
        int x2 = (int) Math.round(effect.originX() + effect.aimX() * range);
        int y2 = (int) Math.round(effect.originY() + effect.aimY() * range);
        g.setStroke(new BasicStroke(34, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(withAlpha(SpellElementPalette.colorFor(elements.getFirst()), (int) (50 * opacity)));
        g.drawLine((int) effect.originX(), (int) effect.originY(), x2, y2);
        for (int i = 0; i < elements.size(); i++) {
            g.setStroke(new BasicStroke(Math.max(5, 23 - i * 5), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(withAlpha(SpellElementPalette.colorFor(elements.get(i)), (int) (220 * opacity)));
            g.drawLine((int) effect.originX(), (int) effect.originY(), x2, y2);
        }
    }

    private static void paintCircle(Graphics2D g, RunSpellEffect effect, List<String> elements, double opacity) {
        double extent = effect.preset().points().stream()
                .mapToDouble(p -> Math.hypot(p.x() - .5, p.y() - .5)).max().orElse(.18);
        int radius = (int) Math.max(70, extent * 520);
        int x = (int) effect.originX() - radius;
        int y = (int) effect.originY() - radius;
        g.setColor(withAlpha(SpellElementPalette.colorFor(elements.getFirst()), (int) (34 * opacity)));
        g.fillOval(x, y, radius * 2, radius * 2);
        for (int i = 0; i < elements.size(); i++) {
            int inset = i * 7;
            int ringRadius = Math.max(12, radius - inset);
            g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(withAlpha(SpellElementPalette.colorFor(elements.get(i)), (int) (225 * opacity)));
            g.drawOval((int) effect.originX() - ringRadius, (int) effect.originY() - ringRadius,
                    ringRadius * 2, ringRadius * 2);
        }
    }

    private static void paintFreeform(Graphics2D g, RunSpellEffect effect, List<String> elements, double opacity) {
        List<SpellPoint> points = effect.preset().points();
        if (points.size() < 3) {
            paintLine(g, effect, elements, opacity);
            return;
        }
        Polygon polygon = new Polygon();
        for (SpellPoint point : points) {
            double forward = (point.x() - .5) * 500;
            double side = (point.y() - .5) * 500;
            double x = effect.originX() + forward * effect.aimX() - side * effect.aimY();
            double y = effect.originY() + forward * effect.aimY() + side * effect.aimX();
            polygon.addPoint((int) Math.round(x), (int) Math.round(y));
        }
        g.setColor(withAlpha(SpellElementPalette.colorFor(elements.getFirst()), (int) (38 * opacity)));
        g.fillPolygon(polygon);
        for (int i = 0; i < elements.size(); i++) {
            g.setStroke(new BasicStroke(Math.max(3, 16 - i * 4), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(withAlpha(SpellElementPalette.colorFor(elements.get(i)), (int) (230 * opacity)));
            g.drawPolygon(polygon);
        }
    }

    private static void paintFallback(Graphics2D g, RunSpellEffect effect, List<String> elements, double opacity) {
        int radius = (int) (26 + 12 * opacity);
        g.setColor(withAlpha(SpellElementPalette.colorFor(elements.getFirst()), (int) (220 * opacity)));
        g.fillOval((int) effect.originX() - radius, (int) effect.originY() - radius, radius * 2, radius * 2);
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alpha)));
    }
}
