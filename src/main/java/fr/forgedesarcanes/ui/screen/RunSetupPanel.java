package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.application.run.RunConfiguration;
import fr.forgedesarcanes.domain.character.CharacterClassDefinition;
import fr.forgedesarcanes.domain.character.PlayerSkin;
import fr.forgedesarcanes.domain.spell.SpellPreset;
import fr.forgedesarcanes.domain.spell.SpellPoint;
import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class RunSetupPanel extends JPanel {
    public RunSetupPanel(GameCatalog catalog, List<SpellPreset> presets, PlayerSkin playerSkin,
                         Runnable back, Consumer<RunConfiguration> startRun) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        JPanel card = new JPanel();
        card.setBackground(Theme.PANEL);
        card.setBorder(new EmptyBorder(28, 34, 28, 34));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Préparer la run");
        title.setForeground(Theme.TEXT); title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel path = new JLabel("Ruines des Cendres → Forêt des Murmures → Citadelle de l’Orage");
        path.setForeground(Theme.MUTED); path.setAlignmentX(Component.CENTER_ALIGNMENT);
        JComboBox<CharacterClassDefinition> classPicker = new JComboBox<>(catalog.classes().toArray(CharacterClassDefinition[]::new));
        classPicker.setMaximumSize(new Dimension(380, 36));
        JList<SpellPreset> spellPicker = new JList<>(presets.toArray(SpellPreset[]::new));
        spellPicker.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        spellPicker.setVisibleRowCount(3);
        JLabel hint = new JLabel(presets.isEmpty() ? "Crée un preset dans l’atelier avant de commencer." : "Choisis jusqu’à trois sorts.");
        hint.setForeground(Theme.MUTED);
        JButton start = new JButton("Lancer une run");
        start.setEnabled(!presets.isEmpty());
        start.addActionListener(event -> {
            List<SpellPreset> selected = spellPicker.getSelectedValuesList();
            if(selected.isEmpty()) { JOptionPane.showMessageDialog(this,"Sélectionne au moins un sort."); return; }
            startRun.accept(new RunConfiguration((CharacterClassDefinition)classPicker.getSelectedItem(), selected, playerSkin));
        });
        JButton backButton = new JButton("Retour");
        backButton.addActionListener(event -> back.run());
        card.add(title); card.add(Box.createVerticalStrut(10)); card.add(path);
        card.add(Box.createVerticalStrut(18)); card.add(new JLabel("Classe pour cette run")); card.add(classPicker);
        card.add(Box.createVerticalStrut(12));
        JLabel skinChoice=new JLabel(playerSkin==null?"Skin : apparence par défaut":"Skin : "+playerSkin.name());
        skinChoice.setForeground(Theme.ACCENT);
        card.add(skinChoice);
        card.add(Box.createVerticalStrut(12)); card.add(new JLabel("Sorts équipés (maximum 3)"));
        card.add(new JScrollPane(spellPicker)); card.add(hint); card.add(Box.createVerticalStrut(16));
        card.add(start); card.add(Box.createVerticalStrut(8)); card.add(backButton);
        add(card);
    }
}
