package dev.lumenmc.ui.overlay;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.logic.ButtonColumn;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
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

    private static final Map<Screen, List<Stacked>> COLUMNS = new WeakHashMap<>();

    private record Stacked(String id, AbstractWidget button, Supplier<int[]> columnTop, Supplier<int[]> movedBase, int priority) {
    }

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
        place(screen, id, button, defaultPos, prefs);
        ScreenEvents.beforeExtract(screen).register((s, g, mx, my, d) -> place(screen, id, button, defaultPos, prefs));
        draggable(screen, id, button, defaultPos, prefs);
        return true;
    }

    /**
     * Like {@link #add}, but the button joins a self-stacking column: buttons not moved by the player are placed top-down at
     * the column's x, lowest {@code priority} first, skipping every other visible widget of the screen (so buttons that other
     * mods add at fixed spots are not covered). A button the player dragged leaves the column and stays at {@code movedBase}
     * plus the saved offset, which keeps positions saved with {@link #add}.
     *
     * @param columnTop top-left corner of the column, asked every frame
     * @param movedBase the spot saved offsets are relative to (what {@code add} would have used as default)
     */
    public static boolean addStacked(Screen screen, String id, Component name, AbstractWidget button,
                                     Supplier<int[]> columnTop, Supplier<int[]> movedBase, int priority) {
        KNOWN.put(id, name);
        ButtonPrefs prefs = ButtonStore.prefs();
        if (!prefs.isEnabled(id)) return false;

        Screens.getWidgets(screen).add(button);
        List<Stacked> column = COLUMNS.computeIfAbsent(screen, k -> new ArrayList<>());
        // a resize rebuilds the widgets: forget the buttons that are gone
        column.removeIf(s -> !Screens.getWidgets(screen).contains(s.button) || s.id.equals(id));
        column.add(new Stacked(id, button, columnTop, movedBase, priority));
        column.sort(Comparator.<Stacked>comparingInt(s -> s.priority).thenComparing(s -> s.id));
        stack(screen, prefs);
        ScreenEvents.beforeExtract(screen).register((s, g, mx, my, d) -> stack(screen, prefs));
        draggable(screen, id, button, movedBase, prefs);
        return true;
    }

    private static void stack(Screen screen, ButtonPrefs prefs) {
        List<Stacked> column = COLUMNS.get(screen);
        if (column == null) return;
        List<AbstractWidget> flowing = new ArrayList<>();
        for (Stacked s : column) {
            if (prefs.dx(s.id) != 0 || prefs.dy(s.id) != 0) place(screen, s.id, s.button, s.movedBase, prefs);
            else flowing.add(s.button);
        }
        List<Rect> taken = new ArrayList<>();
        for (AbstractWidget w : Screens.getWidgets(screen)) {
            if (w.visible && !flowing.contains(w)) taken.add(new Rect(w.getX(), w.getY(), w.getWidth(), w.getHeight()));
        }
        for (Stacked s : column) {
            if (!flowing.contains(s.button) || !s.button.visible) continue;
            int[] top = s.columnTop.get();
            int[] p = ButtonColumn.place(top[0], top[1], s.button.getWidth(), s.button.getHeight(), screen.width, screen.height, taken);
            s.button.setX(p[0]);
            s.button.setY(p[1]);
            taken.add(new Rect(p[0], p[1], s.button.getWidth(), s.button.getHeight()));
        }
    }

    private static void draggable(Screen screen, String id, AbstractWidget button, Supplier<int[]> defaultPos, ButtonPrefs prefs) {
        Decorated.mark(screen);
        Drag drag = new Drag();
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
