package fr.forgedesarcanes.domain.character;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerSkinTest {
    @Test
    void keepsPlayerDrawnPixelColors() {
        PlayerSkin skin = new PlayerSkin("Test", 2, 2,
                List.of(0, 0xFFFF0000, 0xFF00FF00, 0));
        assertEquals(0xFFFF0000, skin.argbAt(1, 0));
        assertEquals(0xFF00FF00, skin.argbAt(0, 1));
    }

    @Test
    void rejectsPixelDataWithWrongDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> new PlayerSkin("Test", 2, 2, List.of(0, 0, 0)));
    }
}
