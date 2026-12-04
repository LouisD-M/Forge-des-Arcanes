package fr.forgedesarcanes.infrastructure.skin;

import fr.forgedesarcanes.domain.character.PlayerSkin;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Persistance locale du skin personnalisé, en PNG pour rester facilement éditable. */
public final class CustomSkinStore {
    private static final Path FILE = Path.of(System.getProperty("user.home"),
            ".forge-des-arcanes", "custom-skin.png");

    private CustomSkinStore() {}

    public static Optional<PlayerSkin> load() {
        if (!Files.isRegularFile(FILE)) return Optional.empty();
        try {
            BufferedImage image = ImageIO.read(FILE.toFile());
            if (image == null) return Optional.empty();
            List<Integer> pixels = new ArrayList<>(image.getWidth() * image.getHeight());
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) pixels.add(image.getRGB(x, y));
            }
            return Optional.of(new PlayerSkin("Mon skin", image.getWidth(), image.getHeight(), pixels));
        } catch (IOException | IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    public static void save(PlayerSkin skin) throws IOException {
        BufferedImage image = new BufferedImage(skin.width(), skin.height(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < skin.height(); y++) {
            for (int x = 0; x < skin.width(); x++) image.setRGB(x, y, skin.argbAt(x, y));
        }
        Files.createDirectories(FILE.getParent());
        ImageIO.write(image, "png", FILE.toFile());
    }
}
