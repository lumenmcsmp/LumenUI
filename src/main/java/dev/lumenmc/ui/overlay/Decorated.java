package dev.lumenmc.ui.overlay;

import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.ApiStatus;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/**
 * Remembers which screens carry LumenUI content (an overlay panel or a screen button), so compatibility code (InvMove)
 * can treat only those differently from the untouched vanilla screen.
 */
@ApiStatus.Internal
public final class Decorated {
    private static final Map<Screen, BooleanSupplier> SCREENS = new WeakHashMap<>();

    private Decorated() {
    }

    /** Marks the screen as decorated. {@code typing} says whether one of our text boxes is focused right now. */
    static synchronized void mark(Screen screen, BooleanSupplier typing) {
        BooleanSupplier old = SCREENS.get(screen);
        SCREENS.put(screen, old == null ? typing : () -> old.getAsBoolean() || typing.getAsBoolean());
    }

    public static synchronized boolean is(Screen screen) {
        return SCREENS.containsKey(screen);
    }

    /** True when a text box added by LumenUI on this screen has the focus (keys must go to it, not to movement). */
    public static synchronized boolean typing(Screen screen) {
        BooleanSupplier s = SCREENS.get(screen);
        return s != null && s.getAsBoolean();
    }
}
