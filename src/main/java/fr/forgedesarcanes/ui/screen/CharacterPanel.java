package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.domain.character.CharacterDefinition;
import fr.forgedesarcanes.domain.character.PlayerSkin;
import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.infrastructure.skin.CustomSkinStore;
import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class CharacterPanel extends JPanel {
    public CharacterPanel(GameCatalog catalog, PlayerSkin initialSkin,
                          Consumer<PlayerSkin> applySkin, Runnable back) {
        setLayout(new BorderLayout(18, 18));
        setBorder(new EmptyBorder(20, 26, 20, 26));
        setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Personnage et skin personnalisé");
        title.setForeground(Theme.TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setBackground(Theme.PANEL);
        form.setBorder(new EmptyBorder(18, 18, 18, 18));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JComboBox<CharacterDefinition> characters =
                new JComboBox<>(catalog.characters().toArray(CharacterDefinition[]::new));
        JTextField skinName = new JTextField(initialSkin == null ? "Mon skin" : initialSkin.name(), 16);
        JButton color = new JButton("Choisir une couleur…");
        JButton erase = new JButton("Tout effacer");
        JToggleButton eraser = new JToggleButton("Gomme");
        JButton apply = new JButton("Appliquer le skin");
        JButton backButton = new JButton("Retour au menu");
        JLabel hint = new JLabel("<html>Dessine pixel par pixel.<br>Le fond transparent garde le halo du mage.</html>");
        hint.setForeground(Theme.MUTED);
        SkinCanvas canvas = new SkinCanvas(initialSkin);

        color.addActionListener(event -> {
            Color selected = JColorChooser.showDialog(this, "Couleur du pinceau", canvas.brushColor());
            if (selected != null) canvas.setBrushColor(selected);
        });
        erase.addActionListener(event -> canvas.clear());
        eraser.addActionListener(event -> canvas.setEraser(eraser.isSelected()));
        apply.addActionListener(event -> {
            String name = skinName.getText().isBlank() ? "Mon skin" : skinName.getText().trim();
            PlayerSkin skin = canvas.snapshot(name);
            try {
                CustomSkinStore.save(skin);
                applySkin.accept(skin);
                JOptionPane.showMessageDialog(this, "Skin enregistré et appliqué à la prochaine run.");
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(this, "Impossible d'enregistrer le skin : " + exception.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        backButton.addActionListener(event -> back.run());

        form.add(new JLabel("Personnage"));
        form.add(Box.createVerticalStrut(6));
        form.add(characters);
        form.add(Box.createVerticalStrut(18));
        form.add(new JLabel("Nom du skin"));
        form.add(Box.createVerticalStrut(6));
        form.add(skinName);
        form.add(Box.createVerticalStrut(14));
        form.add(color);
        form.add(Box.createVerticalStrut(8));
        form.add(erase);
        form.add(Box.createVerticalStrut(8));
        form.add(eraser);
        form.add(Box.createVerticalGlue());
        form.add(apply);
        form.add(Box.createVerticalStrut(8));
        form.add(backButton);
        add(form, BorderLayout.WEST);

        JPanel drawing = new JPanel(new BorderLayout(8, 8));
        drawing.setOpaque(false);
        JLabel drawingHint = new JLabel("Zone de dessin 32 × 32 — clique et fais glisser");
        drawingHint.setForeground(Theme.MUTED);
        drawing.add(drawingHint, BorderLayout.NORTH);
        drawing.add(canvas, BorderLayout.CENTER);
        add(drawing, BorderLayout.CENTER);
    }

    private static final class SkinCanvas extends JPanel {
        private static final int GRID_SIZE = 32;
        private final int[][] pixels = new int[GRID_SIZE][GRID_SIZE];
        private Color brushColor = new Color(255, 220, 80);
        private boolean eraserEnabled;

        private SkinCanvas(PlayerSkin initialSkin) {
            setBackground(new Color(10, 14, 23));
            setPreferredSize(new Dimension(384, 384));
            setBorder(BorderFactory.createLineBorder(new Color(82, 98, 122), 1));
            if (initialSkin != null) {
                for (int y = 0; y < GRID_SIZE; y++) {
                    for (int x = 0; x < GRID_SIZE; x++) {
                        if (x < initialSkin.width() && y < initialSkin.height()) {
                            pixels[y][x] = initialSkin.argbAt(x, y);
                        }
                    }
                }
            }
            MouseAdapter painter = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent event) { paintPixel(event); }
                @Override public void mouseDragged(MouseEvent event) { paintPixel(event); }
            };
            addMouseListener(painter);
            addMouseMotionListener(painter);
        }

        private Color brushColor() { return brushColor; }
        private void setBrushColor(Color color) { brushColor = color; }
        private void setEraser(boolean enabled) { eraserEnabled = enabled; }
        private void clear() {
            for (int[] row : pixels) java.util.Arrays.fill(row, 0);
            repaint();
        }
        private void paintPixel(MouseEvent event) {
            int cell = Math.min(getWidth(), getHeight()) / GRID_SIZE;
            if (cell <= 0) return;
            int offsetX = (getWidth() - cell * GRID_SIZE) / 2;
            int offsetY = (getHeight() - cell * GRID_SIZE) / 2;
            int x = (event.getX() - offsetX) / cell;
            int y = (event.getY() - offsetY) / cell;
            if (x < 0 || y < 0 || x >= GRID_SIZE || y >= GRID_SIZE) return;
            pixels[y][x] = eraserEnabled ? 0 : brushColor.getRGB();
            repaint();
        }
        private PlayerSkin snapshot(String name) {
            List<Integer> data = new ArrayList<>(GRID_SIZE * GRID_SIZE);
            for (int[] row : pixels) for (int pixel : row) data.add(pixel);
            return new PlayerSkin(name, GRID_SIZE, GRID_SIZE, data);
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            int side = Math.min(getWidth(), getHeight());
            int cell = side / GRID_SIZE;
            int left = (getWidth() - cell * GRID_SIZE) / 2;
            int top = (getHeight() - cell * GRID_SIZE) / 2;
            for (int y = 0; y < GRID_SIZE; y++) {
                for (int x = 0; x < GRID_SIZE; x++) {
                    if ((pixels[y][x] >>> 24) != 0) {
                        g.setColor(new Color(pixels[y][x], true));
                        g.fillRect(left + x * cell, top + y * cell, cell, cell);
                    }
                    g.setColor(new Color(255, 255, 255, 36));
                    g.drawRect(left + x * cell, top + y * cell, cell, cell);
                }
            }
            g.dispose();
        }
    }
}
