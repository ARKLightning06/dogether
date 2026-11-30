package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.awt.Font;
import org.junit.jupiter.api.Test;

/**
 * Tests for the shared Theme.
 */
class ThemeTest {

    @Test
    void pastelsCycleThroughFiveColours() {
        assertEquals(Theme.PINK, Theme.getPastel(0));
        assertEquals(Theme.SKY, Theme.getPastel(4));
        assertEquals(Theme.PINK, Theme.getPastel(5));
    }

    @Test
    void neighbouringListsGetDifferentPastels() {
        assertNotEquals(Theme.getPastel(0), Theme.getPastel(1));
    }

    @Test
    void negativeIndexStillGivesAPastel() {
        assertEquals(Theme.SKY, Theme.getPastel(-1));
    }

    @Test
    void fontsUseTheRequestedSizeAndStyle() {
        final Font body = Theme.getBodyFont(Font.PLAIN, 13f);
        assertEquals(13f, body.getSize2D());
        assertEquals(Font.PLAIN, body.getStyle());
        assertEquals(Font.BOLD, Theme.getTitleFont(20f).getStyle());
    }
}
