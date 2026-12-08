package dev.lumenmc.ui.compat;

import dev.lumenmc.ui.dialog.ConfirmDialog;
import dev.lumenmc.ui.dialog.ItemPicker;
import dev.lumenmc.ui.dialog.TextPrompt;
import dev.lumenmc.ui.widget.ColorPicker;
import dev.lumenmc.ui.widget.Dropdown;
import net.minecraft.client.gui.screens.Screen;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OwnScreensTest {
    @Test
    void dialogsAndPopupsCountAsLumenScreens() {
        for (Class<?> c : List.of(ConfirmDialog.class, TextPrompt.class, Dropdown.class, ColorPicker.class, ItemPicker.class)) {
            assertTrue(OwnScreens.is(c), c.getSimpleName());
        }
        assertFalse(OwnScreens.is(Screen.class));
    }
}
