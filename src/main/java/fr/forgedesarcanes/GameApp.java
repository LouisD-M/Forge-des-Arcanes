package fr.forgedesarcanes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Point d'entrée du jeu « Forge des Arcanes ». */
public final class GameApp {
    private static final Color BACKGROUND = new Color(15, 20, 32);
    private static final Color PANEL = new Color(25, 33, 49);
    private static final Color MUTED = new Color(165, 176, 195);
    private static final Color ACCENT = new Color(103, 232, 185);

    private final JFrame window = new JFrame("Forge des Arcanes");
    private final CardLayout screens = new CardLayout();
    private final JPanel screenContainer = new JPanel(screens);

    private GameApp() {
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setMinimumSize(new Dimension(760, 520));
        window.setSize(960, 640);
        window.setLocationRelativeTo(null);
        window.setContentPane(screenContainer);

        screenContainer.add(createMenu(), "menu");
        screenContainer.add(createStartScreen(), "game");
        screens.show(screenContainer, "menu");
    }

    private JPanel createMenu() {
        JPanel page = new GradientPanel();
        page.setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setOpaque(true);
        card.setBackground(PANEL);
        card.setBorder(new EmptyBorder(42, 54, 42, 54));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel eyebrow = label("SURVIVAL • CRÉATION DE SORTS", 12, ACCENT, Font.BOLD);
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = label("Forge des Arcanes", 42, Color.WHITE, Font.BOLD);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = label("Survis aux hordes. Invente tes propres sorts.", 16, MUTED, Font.PLAIN);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton playButton = new JButton("Jouer");
        styleButton(playButton, ACCENT, BACKGROUND);
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        playButton.addActionListener(event -> screens.show(screenContainer, "game"));

        JButton quitButton = new JButton("Quitter");
        styleButton(quitButton, new Color(49, 61, 81), Color.WHITE);
        quitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitButton.addActionListener(event -> window.dispose());

        card.add(eyebrow);
        card.add(Box.createVerticalStrut(18));
        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(description);
        card.add(Box.createVerticalStrut(34));
        card.add(playButton);
        card.add(Box.createVerticalStrut(12));
        card.add(quitButton);

        page.add(card);
        return page;
    }

    private JPanel createStartScreen() {
        JPanel page = new GradientPanel();
        page.setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setBackground(PANEL);
        card.setBorder(new EmptyBorder(38, 48, 38, 48));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = label("L’arène se prépare", 28, Color.WHITE, Font.BOLD);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel description = label("Gagne de l’XP, assemble des effets et façonne tes sorts.",
                15, MUTED, Font.PLAIN);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton backButton = new JButton("Retour au menu");
        styleButton(backButton, ACCENT, BACKGROUND);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.addActionListener(event -> screens.show(screenContainer, "menu"));

        card.add(title);
        card.add(Box.createVerticalStrut(14));
        card.add(description);
        card.add(Box.createVerticalStrut(28));
        card.add(backButton);
        page.add(card);
        return page;
    }

    private static JLabel label(String text, int size, Color color, int weight) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", weight, size));
        label.setForeground(color);
        return label;
    }

    private static void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(260, 48));
        button.setPreferredSize(new Dimension(260, 48));
    }

    private static final class GradientPanel extends JPanel {
        private GradientPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setPaint(new GradientPaint(0, 0, new Color(19, 29, 47), getWidth(), getHeight(), BACKGROUND));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameApp().window.setVisible(true));
    }
}
