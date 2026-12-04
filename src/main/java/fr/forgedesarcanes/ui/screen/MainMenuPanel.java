package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class MainMenuPanel extends JPanel {
    public MainMenuPanel(Runnable play, Runnable character, Runnable workshop, Runnable codex, Runnable quit) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        JPanel card = new JPanel();
        card.setBackground(Theme.PANEL);
        card.setBorder(new EmptyBorder(40, 54, 40, 54));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel eyebrow = label("SURVIVAL • CRÉATION DE SORTS", 12, Theme.ACCENT, Font.BOLD);
        JLabel title = label("Forge des Arcanes", 40, Theme.TEXT, Font.BOLD);
        JLabel intro = label("Survis aux hordes, invente tes sorts et traverse trois mondes.", 15, Theme.MUTED, Font.PLAIN);
        card.add(center(eyebrow)); card.add(Box.createVerticalStrut(12));
        card.add(center(title)); card.add(Box.createVerticalStrut(10)); card.add(center(intro));
        card.add(Box.createVerticalStrut(30));
        addButton(card, "Jouer", play, true);
        addButton(card, "Personnage", character, false);
        addButton(card, "Atelier de sorts", workshop, false);
        addButton(card, "Codex", codex, false);
        addButton(card, "Quitter", quit, false);
        add(card);
    }

    private static JLabel label(String text, int size, Color color, int style) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", style, size));
        label.setForeground(color);
        return label;
    }

    private static Component center(Component component) {
        if (component instanceof JComponent c) c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return component;
    }

    private static void addButton(JPanel parent, String text, Runnable action, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(primary ? Theme.BACKGROUND : Theme.TEXT);
        button.setBackground(primary ? Theme.ACCENT : new Color(49, 61, 81));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(280, 44));
        button.setPreferredSize(new Dimension(280, 44));
        button.addActionListener(event -> action.run());
        parent.add(button);
        parent.add(Box.createVerticalStrut(9));
    }
}
