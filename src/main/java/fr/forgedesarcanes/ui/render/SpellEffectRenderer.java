package fr.forgedesarcanes.ui.render;

import fr.forgedesarcanes.application.run.RunSpellEffect;
import fr.forgedesarcanes.domain.spell.SpellBehavior;
import fr.forgedesarcanes.domain.spell.SpellGeometry;
import fr.forgedesarcanes.domain.spell.SpellPoint;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.List;

/** Dessine la zone exacte d'un sort, au-dessus des acteurs pour rester lisible. */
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
        double range = SpellGeometry.lineLength(effect.preset().points());
        double normalX = -effect.aimY();
        double normalY = effect.aimX();
        g.setStroke(new BasicStroke(78, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(withAlpha(SpellElementPalette.colorFor(elements.getFirst()), (int) (78 * opacity)));
        drawOffsetLine(g, effect, range, normalX, normalY, 0);
        double laneWidth = SpellGeometry.LINE_HALF_WIDTH * 2 / elements.size();
        for (int i = 0; i < elements.size(); i++) {
            double offset = (i - (elements.size() - 1) / 2.0) * laneWidth;
            g.setStroke(new BasicStroke((float) (laneWidth + 2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(withAlpha(SpellElementPalette.colorFor(elements.get(i)), (int) (245 * opacity)));
            drawOffsetLine(g, effect, range, normalX, normalY, offset);
        }
    }

    private static void drawOffsetLine(Graphics2D g, RunSpellEffect effect, double range,
                                       double normalX, double normalY, double offset) {
        int x1 = (int) Math.round(effect.originX() + normalX * offset);
        int y1 = (int) Math.round(effect.originY() + normalY * offset);
        int x2 = (int) Math.round(effect.originX() + effect.aimX() * range + normalX * offset);
        int y2 = (int) Math.round(effect.originY() + effect.aimY() * range + normalY * offset);
        g.drawLine(x1, y1, x2, y2);
    }

    private static void paintCircle(Graphics2D g, RunSpellEffect effect, List<String> elements, double opacity) {
        int radius = (int) Math.round(SpellGeometry.circleRadius(effect.preset().points()));
        int x = (int) Math.round(effect.originX()) - radius;
        int y = (int) Math.round(effect.originY()) - radius;
        Color primary = SpellElementPalette.colorFor(elements.getFirst());
        if (effect.preset().behavior() == SpellBehavior.ORBIT) {
            g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(withAlpha(primary, (int) (210 * opacity)));
            g.drawOval(x, y, radius * 2, radius * 2);
            int start = (int) Math.toDegrees(effect.phase() * 5.2);
            g.setStroke(new BasicStroke(11, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(withAlpha(Color.WHITE, (int) (235 * opacity)));
            g.drawArc(x, y, radius * 2, radius * 2, -start, 48);
            double angle = effect.phase() * 5.2;
            int orbX = (int) (effect.originX() + Math.cos(angle) * radius);
            int orbY = (int) (effect.originY() - Math.sin(angle) * radius);
            g.setColor(withAlpha(primary, (int) (255 * opacity)));
            g.fillOval(orbX - 8, orbY - 8, 16, 16);
            return;
        }
        g.setColor(withAlpha(primary, (int) (66 * opacity)));
        g.fillOval(x, y, radius * 2, radius * 2);
        for (int k = 0; k < elements.size(); k++) {
            int inset = k * 7;
            int ringRadius = Math.max(12, radius - inset);
            g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(withAlpha(SpellElementPalette.colorFor(elements.get(k)), (int) (248 * opacity)));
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
            double forward = (point.x() - .5) * SpellGeometry.FREEFORM_SCALE;
            double side = (point.y() - .5) * SpellGeometry.FREEFORM_SCALE;
            double x = effect.originX() + forward * effect.aimX() - side * effect.aimY();
            double y = effect.originY() + forward * effect.aimY() + side * effect.aimX();
            polygon.addPoint((int) Math.round(x), (int) Math.round(y));
        }
        g.setColor(withAlpha(SpellElementPalette.colorFor(elements.getFirst()), (int) (88 * opacity)));
        g.fillPolygon(polygon);
        g.setStroke(new BasicStroke(18, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(withAlpha(SpellElementPalette.colorFor(elements.getFirst()), (int) (95 * opacity)));
        g.drawPolygon(polygon);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < elements.size(); i++) {
            g.setColor(withAlpha(SpellElementPalette.colorFor(elements.get(i)), (int) (250 * opacity)));
            g.drawPolygon(polygon);
            SpellPoint marker = points.get(i % points.size());
            double forward = (marker.x() - .5) * SpellGeometry.FREEFORM_SCALE;
            double side = (marker.y() - .5) * SpellGeometry.FREEFORM_SCALE;
            int x = (int) Math.round(effect.originX() + forward * effect.aimX() - side * effect.aimY());
            int y = (int) Math.round(effect.originY() + forward * effect.aimY() + side * effect.aimX());
            g.fillOval(x - 5, y - 5, 10, 10);
        }
    }

    private static void paintFallback(Graphics2D g, RunSpellEffect effect, List<String> elements, double opacity) {
        int radius = (int) (26 + 12 * opacity);
        g.setColor(withAlpha(SpellElementPalette.colorFor(elements.getFirst()), (int) (245 * opacity)));
        g.fillOval((int) effect.originX() - radius, (int) effect.originY() - radius, radius * 2, radius * 2);
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alpha)));
    }
}
