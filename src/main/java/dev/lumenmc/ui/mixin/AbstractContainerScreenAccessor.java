package dev.lumenmc.ui.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads where a container window is (it moves with the recipe book) and which slot the cursor is on. */
@ApiStatus.Internal
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int lumenui$leftPos();

    @Accessor("topPos")
    int lumenui$topPos();

    @Accessor("imageWidth")
    int lumenui$imageWidth();

    @Accessor("imageHeight")
    int lumenui$imageHeight();

    @Accessor("hoveredSlot")
    Slot lumenui$hoveredSlot();
}
