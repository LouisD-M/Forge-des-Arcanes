package fr.forgedesarcanes.ui;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.application.run.RunConfiguration;
import fr.forgedesarcanes.ui.screen.*;

import javax.swing.*;
import java.awt.*;

public final class MainWindow extends JFrame {
    private final GameCatalog catalog;
    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);
    private ArenaPanel arena;

    public MainWindow(GameCatalog catalog) {
        super("Forge des Arcanes");
        this.catalog = catalog;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 560));
        setSize(1024, 700);
        setLocationRelativeTo(null);
        screens.add(new MainMenuPanel(() -> show("run"), () -> show("character"),
                () -> show("workshop"), () -> show("codex"), this::dispose), "menu");
        screens.add(new RunSetupPanel(catalog, () -> show("menu"), this::launchRun), "run");
        screens.add(new CharacterPanel(catalog, () -> show("menu")), "character");
        screens.add(new SpellWorkshopPanel(catalog, () -> show("menu")), "workshop");
        screens.add(new CodexPanel(catalog, () -> show("menu")), "codex");
        setContentPane(screens);
    }

    private void launchRun(RunConfiguration configuration) {
        if (arena != null) {
            arena.stop();
            screens.remove(arena);
        }
        arena = new ArenaPanel(catalog, configuration, () -> show("menu"));
        screens.add(arena, "arena");
        show("arena");
        arena.start();
    }

    private void show(String screen) {
        layout.show(screens, screen);
    }
}
