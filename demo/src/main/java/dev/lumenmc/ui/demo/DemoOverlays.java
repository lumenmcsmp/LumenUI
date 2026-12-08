package dev.lumenmc.ui.demo;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Side;
import dev.lumenmc.ui.logic.SlotGridModel;
import dev.lumenmc.ui.overlay.ContainerOverlay;
import dev.lumenmc.ui.overlay.ContainerScreenAccess;
import dev.lumenmc.ui.overlay.SlotGrid;
import dev.lumenmc.ui.widget.Widgets;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Container overlay demo. Inventory: a 9x4 lock grid on the left; click or drag cells and the matching real slots get
 * a red tint. Chest: a 3-state paint grid on the right. Dev only; state is not saved.
 */
final class DemoOverlays {
    private static final int CELL = 14;
    private static final int GAP = 1;

    private static final SlotGridModel INVENTORY = new SlotGridModel(9, 4, 2);
    private static final SlotGridModel CHEST = new SlotGridModel(9, 3, 3);

    private DemoOverlays() {
    }

    static void register() {
        int gridW = INVENTORY.bounds(0, 0, CELL, GAP).w();
        int gridH = INVENTORY.bounds(0, 0, CELL, GAP).h();

        ContainerOverlay.builder(Component.literal("Lock grid"))
                .side(Side.LEFT)
                .size(gridW, gridH + 4 + 20)
                .appliesTo(s -> s instanceof InventoryScreen)
                .content((inner, add) -> {
                    add.accept(new SlotGrid(inner.x(), inner.y(), CELL, GAP, INVENTORY,
                            SlotGrid.defaultPainter(0xFFD03030), () -> { }));
                    add.accept(Widgets.plain(inner.x(), inner.y() + gridH + 4, gridW, Component.literal("Clear"), null, b -> {
                        for (int i = 0; i < INVENTORY.size(); i++) INVENTORY.set(i, 0);
                    }));
                })
                .register();

        ContainerOverlay.builder(Component.literal("Paint"))
                .side(Side.RIGHT)
                .size(CHEST.bounds(0, 0, CELL, GAP).w(), CHEST.bounds(0, 0, CELL, GAP).h())
                .appliesTo(s -> s instanceof ContainerScreen)
                .content((inner, add) -> add.accept(new SlotGrid(inner.x(), inner.y(), CELL, GAP, CHEST,
                        SlotGrid.defaultPainter(0xFF4CAF50, 0xFFD03030), () -> { })))
                .register();

        // Tint the real inventory slots whose lock-grid cell is on: shows ContainerScreenAccess.
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof InventoryScreen inv)) return;
            ScreenEvents.afterExtract(screen).register((s, g, mx, my, d) -> {
                for (Slot slot : inv.getMenu().slots) {
                    if (!(slot.container instanceof Inventory)) continue;
                    int cell = cellFor(slot.getContainerSlot());
                    if (cell < 0 || INVENTORY.get(cell) == 0) continue;
                    Rect r = ContainerScreenAccess.slotRect(inv, slot);
                    g.fill(r.x(), r.y(), r.right(), r.bottom(), 0x66D03030);
                }
            });
        });
    }

    /** Grid cell for an inventory slot: rows 0-2 are slots 9-35, row 3 is the hotbar. -1 for armor/offhand. */
    private static int cellFor(int slot) {
        if (slot >= 0 && slot <= 8) return 3 * 9 + slot;
        if (slot >= 9 && slot <= 35) return slot - 9;
        return -1;
    }
}
