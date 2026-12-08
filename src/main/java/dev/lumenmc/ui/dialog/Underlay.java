package dev.lumenmc.ui.dialog;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/** The screen drawn under a popup (dialog, dropdown, colour picker). It may be absent or not initialized yet. */
@ApiStatus.Internal
public final class Underlay {
    private Underlay() {
    }

    /**
     * Gives the parent the popup's size. A parent that was built but never shown has no widgets yet and cannot be drawn;
     * one left behind by a window resize would draw with the old layout.
     */
    public static void prepare(@Nullable Screen parent, int width, int height) {
        if (parent != null && (parent.width != width || parent.height != height)) parent.init(width, height);
    }

    /** Draws the parent, if any: popups opened from a keybind have none and sit directly over the game. */
    public static void draw(@Nullable Screen parent, GuiGraphicsExtractor g, float partial) {
        if (parent != null) parent.extractRenderState(g, -1, -1, partial);
    }
}
