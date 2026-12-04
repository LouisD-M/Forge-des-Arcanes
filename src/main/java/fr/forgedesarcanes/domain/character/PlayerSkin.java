package fr.forgedesarcanes.domain.character;

import java.util.List;

/** Skin pixel-art transparent, sauvegardé en ARGB ligne par ligne. */
public record PlayerSkin(String name, int width, int height, List<Integer> pixels) {
    public PlayerSkin {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Skin name is required");
        if (width < 1 || height < 1 || width > 128 || height > 128) {
            throw new IllegalArgumentException("Skin dimensions must be between 1 and 128 pixels");
        }
        pixels = List.copyOf(pixels);
        if (pixels.size() != width * height) throw new IllegalArgumentException("Pixel data does not match skin dimensions");
    }

    public int argbAt(int x, int y) { return pixels.get(y * width + x); }
}
