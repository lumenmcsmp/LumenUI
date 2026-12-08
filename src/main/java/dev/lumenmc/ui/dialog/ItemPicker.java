package dev.lumenmc.ui.dialog;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Row;
import dev.lumenmc.ui.layout.UiLayout;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Search;
import dev.lumenmc.ui.screen.LumenScreen;
import dev.lumenmc.ui.widget.SearchBox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Searchable, paged grid of every item and block. Click one to pick it; the id (e.g. "minecraft:stone") goes to onPick. */
public final class ItemPicker extends LumenScreen {
    private static final int CELL = 20;
    private static final int INFO_H = 14;

    private record Entry(Item item, String id, String searchText) {
    }

    private final Consumer<String> onPick;
    private final List<Entry> all = new ArrayList<>();
    private List<Entry> shown = List.of();
    private final Paginator pager = new Paginator();
    private String query = "";
    private Rect grid = new Rect(0, 0, 0, 0);
    private int cols = 1;

    public ItemPicker(Screen parent, Predicate<Item> filter, Consumer<String> onPick) {
        super(Component.translatable("lumenui.item_picker.title"), parent);
        this.onPick = onPick;
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR || !filter.test(item)) continue;
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            String name = nameOf(item).getString();
            all.add(new Entry(item, id, id.substring(id.indexOf(':') + 1).replace('_', ' ') + " " + name));
        }
        refilter();
    }

    public ItemPicker(Screen parent, Consumer<String> onPick) {
        this(parent, item -> true, onPick);
    }

    /**
     * Item components are only bound once game data has loaded: on the title screen (Mod Menu) no ItemStack can be
     * made, so the picker falls back to translated names and letters instead of icons.
     */
    private static boolean hasIcon(Item item) {
        return item.builtInRegistryHolder().areComponentsBound();
    }

    private static Component nameOf(Item item) {
        return hasIcon(item) ? item.getName(new ItemStack(item)) : Component.translatable(item.getDescriptionId());
    }

    /** Grid rows that fit above the info line drawn over the footer buttons. */
    static int rowsFor(int footerY, int top) {
        return Math.max(1, (footerY - INFO_H - top) / CELL);
    }

    private void refilter() {
        shown = all.stream().filter(e -> Search.matches(query, e.searchText())).toList();
        pager.setTotal(shown.size());
    }

    @Override
    protected void init() {
        UiLayout l = layout();
        int bh = theme().buttonHeight();
        int searchY = TITLE_Y + font.lineHeight + 6;
        SearchBox search = addRenderableWidget(new SearchBox(font, l.left(), searchY, l.width(), bh,
                Component.translatable("lumenui.list.search"), query, v -> {
                    query = v;
                    pager.setPage(0);
                    refilter();
                }));
        setInitialFocus(search);
        int top = searchY + bh + 6;
        int footerY = l.footerY();
        cols = Math.max(1, l.width() / CELL);
        int rows = rowsFor(footerY, top);
        pager.setPerPage(cols * rows);
        pager.setTotal(shown.size());
        grid = new Rect(l.left() + (l.width() - cols * CELL) / 2, top, cols * CELL, rows * CELL);

        List<Rect> cells = Row.weighted(new Rect(l.left(), footerY, l.width(), bh), theme().gap(), 1, 1, 3);
        addRenderableWidget(Button.builder(Component.literal("<"), b -> pager.prev())
                .bounds(cells.get(0).x(), footerY, cells.get(0).w(), bh).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> pager.next())
                .bounds(cells.get(1).x(), footerY, cells.get(1).w(), bh).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
                .bounds(cells.get(2).x(), footerY, cells.get(2).w(), bh).build());
    }

    private @Nullable Entry entryAt(double mx, double my) {
        if (!grid.contains(mx, my)) return null;
        int i = pager.from() + (int) ((my - grid.y()) / CELL) * cols + (int) ((mx - grid.x()) / CELL);
        return i < pager.to() ? shown.get(i) : null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            Entry e = entryAt(event.x(), event.y());
            if (e != null) {
                onPick.accept(e.id());
                // The callback may have opened a screen of its own: leave that one on top.
                if (minecraft.gui.screen() == this) minecraft.setScreenAndShow(parent);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (sy < 0) pager.next();
        else if (sy > 0) pager.prev();
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        Entry hovered = entryAt(mouseX, mouseY);
        for (int i = pager.from(); i < pager.to(); i++) {
            int n = i - pager.from();
            int x = grid.x() + (n % cols) * CELL;
            int y = grid.y() + (n / cols) * CELL;
            Entry e = shown.get(i);
            if (e == hovered) g.fill(x, y, x + CELL, y + CELL, palette().rowHover());
            if (hasIcon(e.item())) {
                g.item(new ItemStack(e.item()), x + 2, y + 2);
            } else {
                String name = nameOf(e.item()).getString();
                g.centeredText(font, name.substring(0, Math.min(2, name.length())), x + CELL / 2, y + 6, palette().text());
            }
        }
        Component info = hovered != null ? nameOf(hovered.item())
                : Component.translatable("lumenui.item_picker.count", shown.size());
        int fy = layout().footerY() - 12;
        g.text(font, info, grid.x(), fy, palette().textMuted());
        String page = (pager.page() + 1) + "/" + pager.pages();
        g.text(font, page, grid.right() - font.width(page), fy, palette().textMuted());
    }
}
