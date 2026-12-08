package dev.lumenmc.ui.config;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

/** One option on a {@link ConfigScreen}: it knows its value, its default and how to draw its control. */
public interface ConfigEntry {
    /** Section header this entry is listed under (empty = no header). */
    String section();

    /** Lower-case-insensitive text the search box matches against (label + tooltip). */
    String searchText();

    /** True when the current value equals the default. Entries without a value (actions) are always default. */
    boolean isDefault();

    /** Restores the default value. */
    void reset();

    /** Builds the control (position is set later by the screen, so read it at click time, not at creation). */
    AbstractWidget createWidget(Screen owner, Font font, int width);
}
