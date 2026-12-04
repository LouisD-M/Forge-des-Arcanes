package fr.forgedesarcanes.ui;

import fr.forgedesarcanes.application.catalog.GameCatalog;
import fr.forgedesarcanes.application.run.RunConfiguration;
import fr.forgedesarcanes.domain.spell.SpellPreset;
import fr.forgedesarcanes.domain.character.PlayerSkin;
import fr.forgedesarcanes.infrastructure.skin.CustomSkinStore;
import fr.forgedesarcanes.ui.screen.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public final class MainWindow extends JFrame {
    private final GameCatalog catalog;
    private final List<SpellPreset> presets=new ArrayList<>();
    private final CardLayout layout=new CardLayout();
    private final JPanel screens=new JPanel(layout);
    private ArenaPanel arena;
    private PlayerSkin activeSkin = CustomSkinStore.load().orElse(null);

    public MainWindow(GameCatalog catalog){
        super("Forge des Arcanes");this.catalog=catalog;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);setMinimumSize(new Dimension(820,560));
        setSize(1024,700);setLocationRelativeTo(null);
        screens.add(new MainMenuPanel(()->show("run"),()->show("character"),()->show("workshop"),()->show("codex"),this::dispose),"menu");
        screens.add(new CharacterPanel(catalog,activeSkin,this::applySkin,()->show("menu")),"character");
        screens.add(new SpellWorkshopPanel(catalog,presets,()->show("menu")),"workshop");
        screens.add(new CodexPanel(catalog,()->show("menu")),"codex");
        setContentPane(screens);
    }

    private void applySkin(PlayerSkin skin){
        activeSkin=skin;
    }

    private void launchRun(RunConfiguration configuration){
        if(arena!=null){arena.stop();screens.remove(arena);}
        arena=new ArenaPanel(catalog,configuration,()->show("menu"));
        screens.add(arena,"arena");show("arena");arena.start();
    }

    private void show(String screen){
        if("run".equals(screen)){
            for(Component c:screens.getComponents())if(c instanceof RunSetupPanel)screens.remove(c);
            screens.add(new RunSetupPanel(catalog,presets,activeSkin,()->show("menu"),this::launchRun),"run");
        }
        layout.show(screens,screen);
    }
}
