package dev.lumenmc.ui.overlay;

import org.jetbrains.annotations.ApiStatus;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.mixin.AbstractContainerScreenAccessor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

/** Read access to the window geometry and hovered slot of any container screen, through one shared mixin. */
@ApiStatus.Experimental
public final class ContainerScreenAccess {
    private ContainerScreenAccess() {
    }

    /** The container window (the textured background, not the whole screen). Follows the recipe book. */
    public static Rect window(AbstractContainerScreen<?> screen) {
        AbstractContainerScreenAccessor a = (AbstractContainerScreenAccessor) screen;
        return new Rect(a.lumenui$leftPos(), a.lumenui$topPos(), a.lumenui$imageWidth(), a.lumenui$imageHeight());
    }

    /** Slot under the cursor, or null. */
    public static Slot hoveredSlot(AbstractContainerScreen<?> screen) {
        return ((AbstractContainerScreenAccessor) screen).lumenui$hoveredSlot();
    }

    /** Screen-space rectangle of a slot's 16x16 item area. */
    public static Rect slotRect(AbstractContainerScreen<?> screen, Slot slot) {
        Rect w = window(screen);
        return new Rect(w.x() + slot.x, w.y() + slot.y, 16, 16);
    }
}
