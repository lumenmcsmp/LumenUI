package dev.lumenmc.ui.overlay;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.logic.ButtonPlacement;
import dev.lumenmc.ui.logic.ButtonPrefs;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Adds a mod's button to a vanilla screen in a way the player controls: it can be hidden and dragged
 * (hold the right mouse button on it and move), and the choice is saved per button id. Both are managed in
 * Mod Menu, LumenUI, "Screen buttons".
 *
 * <pre>{@code
 * ScreenButtons.add(screen, "mymod:sort", Component.literal("Sort"), button,
 *         () -> new int[]{window.x() - 22, window.y()});
 * }</pre>
 * The default position is asked every frame, so it follows the window (recipe book); the player's offset is added on top.
 */
@ApiStatus.Experimental
public final class ScreenButtons {
    private static final Map<String, Component> KNOWN = new LinkedHashMap<>();

    private ScreenButtons() {
    }

    /**
     * @param id         stable id, {@code modid:name}; it is the key of the saved choice
     * @param name       shown in the settings screen
     * @param defaultPos top-left corner in screen coordinates when the player has not moved it
     * @return true when the button was added (false: the player hid it)
     */
    public static boolean add(Screen screen, String id, Component name, AbstractWidget button, Supplier<int[]> defaultPos) {
        KNOWN.put(id, name);
        ButtonPrefs prefs = ButtonStore.prefs();
        if (!prefs.isEnabled(id)) return false;

        Screens.getWidgets(screen).add(button);
        Decorated.mark(screen, () -> false);
        Drag drag = new Drag();
        place(screen, id, button, defaultPos, prefs);

        ScreenEvents.beforeExtract(screen).register((s, g, mx, my, d) -> place(screen, id, button, defaultPos, prefs));
        ScreenEvents.afterExtract(screen).register((s, g, mx, my, d) -> {
            if (drag.active) {
                g.outline(button.getX() - 1, button.getY() - 1, button.getWidth() + 2, button.getHeight() + 2,
                        ThemeRegistry.current().palette().popupBorder());
            }
        });
        ScreenMouseEvents.allowMouseClick(screen).register((s, e) -> {
            if (e.button() != InputConstants.MOUSE_BUTTON_RIGHT || !button.visible || !button.isMouseOver(e.x(), e.y())) return true;
            drag.active = true;
            drag.grabX = (int) e.x() - button.getX();
            drag.grabY = (int) e.y() - button.getY();
            return false;
        });
        ScreenMouseEvents.allowMouseDrag(screen).register((s, e, dx, dy) -> {
            if (!drag.active) return true;
            int[] def = defaultPos.get();
            int[] off = ButtonPlacement.offsetFor((int) e.x() - drag.grabX, (int) e.y() - drag.grabY, def[0], def[1],
                    button.getWidth(), button.getHeight(), screen.width, screen.height);
            prefs.setOffset(id, off[0], off[1]);
            return false;
        });
        ScreenMouseEvents.allowMouseRelease(screen).register((s, e) -> {
            if (!drag.active || e.button() != InputConstants.MOUSE_BUTTON_RIGHT) return true;
            drag.active = false;
            ButtonStore.save();
            return false;
        });
        return true;
    }

    private static void place(Screen screen, String id, AbstractWidget button, Supplier<int[]> defaultPos, ButtonPrefs prefs) {
        int[] def = defaultPos.get();
        int[] p = ButtonPlacement.place(def[0], def[1], prefs.dx(id), prefs.dy(id), button.getWidth(), button.getHeight(),
                screen.width, screen.height);
        button.setX(p[0]);
        button.setY(p[1]);
    }

    /** Lets {@link ContainerOverlay} list its panel in the settings screen. */
    static void known(String id, Component name) {
        KNOWN.put(id, name);
    }

    /** Ids seen this session and their names; the settings screen adds the ids that are only saved. */
    public static Map<String, Component> known() {
        return Collections.unmodifiableMap(KNOWN);
    }

    private static final class Drag {
        boolean active;
        int grabX;
        int grabY;
    }
}
