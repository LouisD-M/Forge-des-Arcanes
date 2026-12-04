package fr.forgedesarcanes.ui.render;

import fr.forgedesarcanes.domain.character.PlayerSkin;

import java.awt.image.BufferedImage;

public final class PlayerSkinRenderer {
    private PlayerSkinRenderer() {}

    public static BufferedImage toImage(PlayerSkin skin) {
        if (skin == null) return null;
        BufferedImage image = new BufferedImage(skin.width(), skin.height(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < skin.height(); y++) {
            for (int x = 0; x < skin.width(); x++) image.setRGB(x, y, skin.argbAt(x, y));
        }
        return image;
    }
}
