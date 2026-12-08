package dev.lumenmc.ui.compat;

import dev.lumenmc.ui.dialog.Modal;
import dev.lumenmc.ui.screen.LumenScreen;
import dev.lumenmc.ui.widget.ColorPicker;
import dev.lumenmc.ui.widget.Dropdown;

/** Which screen classes are LumenUI's: the popups extend the vanilla Screen, not LumenScreen. */
final class OwnScreens {
    private OwnScreens() {
    }

    static boolean is(Class<?> screen) {
        return LumenScreen.class.isAssignableFrom(screen) || Modal.class.isAssignableFrom(screen)
                || Dropdown.class.isAssignableFrom(screen) || ColorPicker.class.isAssignableFrom(screen);
    }
}
