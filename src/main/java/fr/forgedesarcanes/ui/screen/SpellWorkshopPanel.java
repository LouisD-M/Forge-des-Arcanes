package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.domain.spell.*;
import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class SpellWorkshopPanel extends JPanel {
    public SpellWorkshopPanel(GameCatalog catalog, Runnable back) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        JPanel card = new JPanel();
        card.setBackground(Theme.PANEL);
        card.setBorder(new EmptyBorder(34, 42, 34, 42));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Atelier de sorts");
        title.setForeground(Theme.TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel explanation = new JLabel("<html>Choisis une forme et un ou plusieurs éléments.<br/>Le dessin libre et l’équilibrage seront ajoutés dans la prochaine étape.</html>");
        explanation.setForeground(Theme.MUTED);
        JComboBox<SpellShape> shapes = new JComboBox<>(catalog.shapes().toArray(SpellShape[]::new));
        JList<SpellElement> elements = new JList<>(catalog.elements().toArray(SpellElement[]::new));
        elements.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        elements.setVisibleRowCount(4);
        JButton preview = new JButton("Aperçu de la combinaison");
        JLabel result = new JLabel(" ");
        result.setForeground(Theme.ACCENT);
        preview.addActionListener(event -> {
            String selected = elements.getSelectedValuesList().stream().map(SpellElement::name)
                    .reduce((a, b) -> a + " + " + b).orElse("Choisis au moins un élément");
            result.setText(shapes.getSelectedItem() + " • " + selected);
        });
        JButton backButton = new JButton("Retour au menu");
        backButton.addActionListener(event -> back.run());

        card.add(title); card.add(Box.createVerticalStrut(12)); card.add(explanation);
        card.add(Box.createVerticalStrut(18)); card.add(new JLabel("Forme"));
        card.add(shapes); card.add(Box.createVerticalStrut(12)); card.add(new JLabel("Éléments (sélection multiple)"));
        card.add(new JScrollPane(elements)); card.add(Box.createVerticalStrut(12));
        card.add(preview); card.add(result); card.add(Box.createVerticalStrut(18)); card.add(backButton);
        add(card);
    }
}
