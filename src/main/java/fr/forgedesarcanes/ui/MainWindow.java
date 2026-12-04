package fr.forgedesarcanes.ui;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.ui.screen.*;

import javax.swing.*;
import java.awt.*;

public final class MainWindow extends JFrame {
    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);

    public MainWindow(GameCatalog catalog) {
        super("Forge des Arcanes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 560));
        setSize(1024, 700);
        setLocationRelativeTo(null);
        screens.add(new MainMenuPanel(() -> show("run"), () -> show("character"),
                () -> show("workshop"), () -> show("codex"), this::dispose), "menu");
        screens.add(new RunSetupPanel(catalog, () -> show("menu")), "run");
        screens.add(new CharacterPanel(catalog, () -> show("menu")), "character");
        screens.add(new SpellWorkshopPanel(catalog, () -> show("menu")), "workshop");
        screens.add(new CodexPanel(catalog, () -> show("menu")), "codex");
        setContentPane(screens);
    }

    private void show(String screen) {
        layout.show(screens, screen);
    }
}
