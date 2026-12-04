package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.domain.character.CharacterClassDefinition;
import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class RunSetupPanel extends JPanel {
    public RunSetupPanel(GameCatalog catalog, Runnable back) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        JPanel card = new JPanel();
        card.setBackground(Theme.PANEL);
        card.setBorder(new EmptyBorder(32, 38, 32, 38));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Préparer la run");
        title.setForeground(Theme.TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel path = new JLabel("Ruines des Cendres → Forêt des Murmures → Citadelle de l’Orage");
        path.setForeground(Theme.MUTED);
        path.setFont(Theme.BODY);
        path.setAlignmentX(Component.CENTER_ALIGNMENT);

        JComboBox<CharacterClassDefinition> classPicker = new JComboBox<>(catalog.classes().toArray(CharacterClassDefinition[]::new));
        classPicker.setMaximumSize(new Dimension(360, 40));
        JButton start = new JButton("Lancer une run");
        start.addActionListener(event -> JOptionPane.showMessageDialog(this,
                "Classe choisie : " + classPicker.getSelectedItem()
                        + "\nLe moteur de combat sera ajouté sur ce socle.",
                "Préparation", JOptionPane.INFORMATION_MESSAGE));
        JButton backButton = new JButton("Retour");
        backButton.addActionListener(event -> back.run());

        card.add(title); card.add(Box.createVerticalStrut(16)); card.add(path);
        card.add(Box.createVerticalStrut(28)); card.add(new JLabel("Classe pour cette run"));
        card.add(Box.createVerticalStrut(8)); card.add(classPicker);
        card.add(Box.createVerticalStrut(22)); card.add(start);
        card.add(Box.createVerticalStrut(10)); card.add(backButton);
        add(card);
    }
}
