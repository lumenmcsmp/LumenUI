package dev.lumenmc.ui.overlay;

import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.ApiStatus;

/**
 * Remembers which screens carry LumenUI content (an overlay panel or a screen button), so compatibility code (InvMove)
 * can treat only those differently from the untouched vanilla screen.
 */
@ApiStatus.Internal
public final class Decorated {
    private static final ScreenMarks<Screen> SCREENS = new ScreenMarks<>();

    private Decorated() {
    }

    /** Marks the screen as decorated. */
    static void mark(Screen screen) {
        SCREENS.mark(screen);
    }

    /** Says whether {@code owner}'s text box on this screen has the focus. */
    static void setTyping(Screen screen, Object owner, boolean on) {
        SCREENS.setTyping(screen, owner, on);
    }

    public static boolean is(Screen screen) {
        return SCREENS.marked(screen);
    }

    /** True when a text box added by LumenUI on this screen has the focus (keys must go to it, not to movement). */
    public static boolean typing(Screen screen) {
        return SCREENS.typing(screen);
    }
}
