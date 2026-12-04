package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.domain.character.*;
import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class CharacterPanel extends JPanel {
    public CharacterPanel(GameCatalog catalog, Runnable back) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        JPanel card = new JPanel();
        card.setBackground(Theme.PANEL);
        card.setBorder(new EmptyBorder(34, 42, 34, 42));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Personnage");
        title.setForeground(Theme.TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JComboBox<CharacterDefinition> characters = new JComboBox<>(catalog.characters().toArray(CharacterDefinition[]::new));
        JComboBox<SkinDefinition> skins = new JComboBox<>(catalog.skins().toArray(SkinDefinition[]::new));
        JLabel note = new JLabel("Le skin est facultatif et restera purement visuel.");
        note.setForeground(Theme.MUTED);
        JButton backButton = new JButton("Retour au menu");
        backButton.addActionListener(event -> back.run());

        card.add(title); card.add(Box.createVerticalStrut(24));
        card.add(new JLabel("Personnage")); card.add(characters);
        card.add(Box.createVerticalStrut(16)); card.add(new JLabel("Skin"));
        card.add(skins); card.add(Box.createVerticalStrut(12)); card.add(note);
        card.add(Box.createVerticalStrut(24)); card.add(backButton);
        add(card);
    }
}
