package fr.forgedesarcanes;

import fr.forgedesarcanes.application.catalog.DefaultGameCatalog;
import fr.forgedesarcanes.ui.MainWindow;

import javax.swing.SwingUtilities;

public final class GameApp {
    private GameApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow(new DefaultGameCatalog()).setVisible(true));
    }
}
