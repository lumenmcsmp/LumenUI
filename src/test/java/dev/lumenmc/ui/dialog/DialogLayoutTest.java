package dev.lumenmc.ui.dialog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DialogLayoutTest {
    @Test
    void manyChoicesStayOnASmallScreen() {
        int height = 240;
        int chrome = 20 + 9 + 8 + 8;
        int text = 9 + 8;
        int shown = ChoiceDialog.visibleChoices(height - chrome - text, 24, 30);
        assertTrue(shown >= 1);
        assertTrue(chrome + text + (shown + 1) * 24 <= height);
        assertEquals(2, ChoiceDialog.visibleChoices(height - chrome - text, 24, 2));
    }

    @Test
    void itemGridNeverRunsIntoItsInfoLine() {
        for (int h = 180; h <= 600; h++) {
            int footerY = h - 24;
            int top = 53;
            assertTrue(top + ItemPicker.rowsFor(footerY, top) * 20 <= footerY - 12, "height " + h);
        }
    }
}
