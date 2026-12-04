package fr.forgedesarcanes.ui.screen;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.domain.enemy.EnemyDefinition;
import fr.forgedesarcanes.domain.spell.SpellElement;
import fr.forgedesarcanes.domain.world.WorldDefinition;
import fr.forgedesarcanes.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class CodexPanel extends JPanel {
    public CodexPanel(GameCatalog catalog, Runnable back) {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(24, 32, 24, 32));
        setBackground(Theme.BACKGROUND);
        JLabel title = new JLabel("Codex");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Theme.TEXT);
        add(title, BorderLayout.NORTH);

        JTextArea text = new JTextArea();
        text.setEditable(false);
        text.setBackground(Theme.PANEL);
        text.setForeground(Theme.TEXT);
        text.setFont(new Font("Monospaced", Font.PLAIN, 14));
        StringBuilder content = new StringBuilder("CLASSES\n");
        catalog.classes().forEach(c -> content.append(" • ").append(c.name()).append(" — ").append(c.description()).append('\n'));
        content.append("\nCOMPORTEMENTS DES SORTS\n");
        content.append(" • Tir traversant — ton tracé avance et traverse les ennemis jusqu'au bord.\n");
        content.append(" • Aura orbitante — ton tracé tourne autour de toi et peut toucher plusieurs fois.\n");
        content.append(" • Zone à impulsions — ta forme se place près d'un ennemi et frappe plusieurs fois.\n");
        content.append("\nÉLÉMENTS\n");
        catalog.elements().forEach((SpellElement e) -> content.append(" • ").append(e.name()).append(" — ").append(e.description()).append('\n'));
        content.append("\nSYNERGIES\n");
        catalog.combos().forEach(combo -> content.append(" • ").append(combo.name()).append(" — ").append(combo.description()).append('\n'));
        content.append("\nMONSTRES ET BOSS\n");
        catalog.enemies().forEach((EnemyDefinition e) -> content.append(" • ").append(e.name()).append(" [").append(e.role()).append("] — ").append(e.description()).append('\n'));
        content.append("\nATTAQUES ENNEMIES ESQUIVABLES\n");
        content.append("Quitte la zone colorée avant la fin du compte à rebours. Les grandes zones préviennent plus longtemps.\n");
        catalog.enemySkillshots().forEach(skill -> content.append(" • ").append(skill.name()).append(" [")
                .append(skill.pattern()).append("] — ").append(Math.round(skill.damage()))
                .append(" dégâts\n"));
        content.append("\nMONDES\n");
        catalog.worlds().forEach((WorldDefinition w) -> content.append(" • ").append(w.name()).append(" — ").append(w.hazardDescription()).append('\n'));
        text.setText(content.toString());
        add(new JScrollPane(text), BorderLayout.CENTER);
        JButton backButton = new JButton("Retour au menu");
        backButton.addActionListener(event -> back.run());
        add(backButton, BorderLayout.SOUTH);
    }
}
