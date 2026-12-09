package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Insets;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Row;
import dev.lumenmc.ui.logic.ListModel;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.logic.Selection;
import dev.lumenmc.ui.theme.Colors;
import dev.lumenmc.ui.theme.Palette;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * A list of {@code T} drawn from a {@link ListModel}: optional group headers (click to collapse), a title and subtitle
 * per row, a colour swatch or item icon, a multi-select checkbox column and small action buttons on the right.
 * Configure it through {@link Config}.
 */
public final class ListView<T> extends RowsWidget<ListModel.Row<T>> {
    /** A small button at the right end of every item row. */
    public record RowAction<T>(Function<T, Component> label, int width, Predicate<T> enabled, Consumer<T> run) {
        public static <T> RowAction<T> of(String label, int width, Consumer<T> run) {
            return new RowAction<>(t -> Component.literal(label), width, t -> true, run);
        }
    }

    /** A small button on every group header; gets the group id and its (filtered) members. */
    public record GroupAction<T>(Function<List<T>, Component> label, int width, BiConsumer<String, List<T>> run) {
    }

    /** Everything that is not the data or the layout. All fields are optional except {@code title} and {@code idOf}. */
    public static final class Config<T> {
        public Function<T, Component> title = t -> Component.literal(String.valueOf(t));
        public @Nullable Function<T, Component> subtitle;
        /** RGB colour (0xRRGGBB) drawn as a thin bar at the row's left. */
        public @Nullable Function<T, Integer> swatch;
        public @Nullable Function<T, ItemStack> icon;
        public Function<T, String> idOf = t -> String.valueOf(t);
        /** Leave out row actions that are disabled for an item instead of drawing them greyed, freeing room for the title. */
        public boolean hideDisabledActions;
        public @Nullable Selection<String> selection;
        public final List<RowAction<T>> actions = new ArrayList<>();
        public final List<GroupAction<T>> groupActions = new ArrayList<>();
        public Function<String, Component> groupLabel = id -> Component.literal(id.isEmpty() ? "-" : id);
        public @Nullable Consumer<T> onActivate;
        /** Runs after anything that may have changed the data or the layout (actions, collapsing, selecting). */
        public Runnable onChanged = () -> { };
    }

    private static final int PAD = 4;
    private static final int CHECK = 12;
    private static final int GAP = 2;

    private final ListModel<T> model;
    private final Config<T> cfg;

    public ListView(int x, int y, int w, int h, int rowH, boolean paged, Scroller scroller, Paginator pager,
                    ListModel<T> model, Config<T> cfg) {
        super(x, y, w, h, rowH, paged, scroller, pager);
        this.model = model;
        this.cfg = cfg;
        refreshRows();
    }

    public void refreshRows() {
        setRows(model.rows());
    }

    // ---- layout of the pieces inside a row ------------------------------------------------------------------

    private int[] actionWidths(boolean group) {
        if (group) {
            int extra = selectMode() ? 1 : 0;
            int[] w = new int[cfg.groupActions.size() + extra];
            for (int i = 0; i < cfg.groupActions.size(); i++) w[i] = cfg.groupActions.get(i).width();
            if (extra == 1) w[w.length - 1] = 32;
            return w;
        }
        return cfg.actions.stream().mapToInt(RowAction::width).toArray();
    }

    /** Indices into {@code cfg.actions} of the buttons drawn for this item (all of them unless disabled ones are hidden). */
    private List<Integer> shownActions(T item) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < cfg.actions.size(); i++) {
            if (!cfg.hideDisabledActions || cfg.actions.get(i).enabled().test(item)) out.add(i);
        }
        return out;
    }

    private List<Rect> itemActionRects(Rect row, List<Integer> shown) {
        int[] w = new int[shown.size()];
        for (int i = 0; i < w.length; i++) w[i] = cfg.actions.get(shown.get(i)).width();
        return Row.rightAligned(inner(row), GAP, w);
    }

    private boolean selectMode() {
        return cfg.selection != null && cfg.selection.mode();
    }

    private static Rect inner(Rect r) {
        return r.inset(new Insets(2, PAD, 2, PAD));
    }

    private List<Rect> actionRects(Rect row, boolean group) {
        return Row.rightAligned(inner(row), GAP, actionWidths(group));
    }

    private Rect checkRect(Rect row) {
        return new Rect(row.x() + PAD, row.centerY() - CHECK / 2, CHECK, CHECK);
    }

    @Override
    protected Component describe(ListModel.Row<T> row) {
        if (row instanceof ListModel.Group<T> grp) {
            return Component.empty().append(cfg.groupLabel.apply(grp.id()))
                    .append(", ").append(Component.translatable("lumenui.narrator.items", grp.count())).append(", ")
                    .append(Component.translatable(grp.collapsed() ? "lumenui.narrator.collapsed" : "lumenui.narrator.expanded"));
        }
        T item = ((ListModel.Item<T>) row).item();
        Component out = Component.empty().append(cfg.title.apply(item));
        if (cfg.subtitle != null) out = out.copy().append(", ").append(cfg.subtitle.apply(item));
        return out;
    }

    // ---- rendering ------------------------------------------------------------------------------------------

    @Override
    protected void renderRow(GuiGraphicsExtractor g, Font font, ListModel.Row<T> row, Rect r, boolean hovered,
                             boolean cursor, Palette p) {
        if (row instanceof ListModel.Group<T> grp) renderGroup(g, font, grp, r, hovered, p);
        else renderItem(g, font, ((ListModel.Item<T>) row).item(), r, hovered, p);
        if (cursor) g.outline(r.x(), r.y(), r.w(), r.h(), p.accent());
    }

    private void renderGroup(GuiGraphicsExtractor g, Font font, ListModel.Group<T> grp, Rect r, boolean hovered,
                             Palette p) {
        g.fill(r.x(), r.y() + 1, r.right(), r.bottom() - 1, hovered ? p.panelAlt() : p.panel());
        List<Rect> acts = actionRects(r, true);
        int free = Row.freeRight(acts, inner(r), GAP) - GAP;
        g.enableScissor(r.x(), r.y(), Math.max(r.x(), free), r.bottom());
        Component label = Component.empty().append(grp.collapsed() ? "> " : "v ").append(cfg.groupLabel.apply(grp.id()))
                .append(" (" + grp.count() + ")");
        g.text(font, label, r.x() + PAD, r.centerY() - font.lineHeight / 2, p.text());
        g.disableScissor();
        List<T> members = model.groupMembers(grp.id());
        for (int i = 0; i < cfg.groupActions.size(); i++) {
            GroupAction<T> a = cfg.groupActions.get(i);
            drawButton(g, font, acts.get(i), a.label().apply(members), true, p);
        }
        if (selectMode()) {
            boolean all = cfg.selection.allSelected(ids(members));
            drawButton(g, font, acts.get(acts.size() - 1), Component.translatable(all ? "lumenui.list.group_none" : "lumenui.list.group_all"), true, p);
        }
    }

    private void renderItem(GuiGraphicsExtractor g, Font font, T item, Rect r, boolean hovered, Palette p) {
        boolean selected = selectMode() && cfg.selection.isSelected(cfg.idOf.apply(item));
        if (selected) g.fill(r.x(), r.y(), r.right(), r.bottom(), p.rowSelected());
        else if (hovered) g.fill(r.x(), r.y(), r.right(), r.bottom(), Colors.withAlpha(p.rowHover(), 0x28));
        int x = r.x() + PAD;
        if (selectMode()) {
            Rect c = checkRect(r);
            g.outline(c.x(), c.y(), c.w(), c.h(), p.textMuted());
            if (selected) g.text(font, "x", c.x() + 3, c.y() + 2, p.text());
            x += CHECK + 4;
        }
        if (cfg.swatch != null) {
            g.fill(x, r.y() + 3, x + 3, r.bottom() - 3, Colors.opaque(cfg.swatch.apply(item)));
            x += 7;
        }
        if (cfg.icon != null) {
            ItemStack stack = cfg.icon.apply(item);
            // No icon, no blank gap: the title starts at the row's left edge.
            if (stack != null && !stack.isEmpty()) {
                g.item(stack, x, r.centerY() - 8);
                x += 20;
            }
        }
        List<Integer> shown = shownActions(item);
        List<Rect> acts = itemActionRects(r, shown);
        int free = Row.freeRight(acts, inner(r), GAP) - GAP;
        g.enableScissor(x, r.y(), Math.max(x, free), r.bottom());
        boolean two = cfg.subtitle != null && rowH >= 20;
        int ty = two ? r.y() + 3 : r.centerY() - font.lineHeight / 2;
        g.text(font, fit(font, cfg.title.apply(item), free - x), x, ty, p.text());
        if (two) g.text(font, fit(font, cfg.subtitle.apply(item), free - x), x, ty + 10, p.textMuted());
        g.disableScissor();
        for (int i = 0; i < shown.size(); i++) {
            RowAction<T> a = cfg.actions.get(shown.get(i));
            drawButton(g, font, acts.get(i), a.label().apply(item), a.enabled().test(item), p);
        }
    }

    /** The text cut to {@code max} pixels with an ellipsis, keeping its colours, so a long title never stops mid-letter. */
    private static net.minecraft.util.FormattedCharSequence fit(Font font, Component text, int max) {
        if (max <= 0 || font.width(text) <= max) return text.getVisualOrderText();
        var head = font.substrByWidth(text, Math.max(0, max - font.width("...")));
        return net.minecraft.util.FormattedCharSequence.composite(
                net.minecraft.locale.Language.getInstance().getVisualOrder(head),
                Component.literal("...").getVisualOrderText());
    }

    private void drawButton(GuiGraphicsExtractor g, Font font, Rect b, Component label, boolean enabled, Palette p) {
        boolean hot = enabled && b.contains(mouseX, mouseY);
        g.fill(b.x(), b.y(), b.right(), b.bottom(), hot ? p.rowSelected() : p.panelAlt());
        g.outline(b.x(), b.y(), b.w(), b.h(), Colors.withAlpha(p.popupBorder(), 0x60));
        int tx = b.x() + (b.w() - font.width(label)) / 2;
        g.text(font, label, tx, b.centerY() - font.lineHeight / 2, enabled ? p.text() : p.textDim());
    }

    // ---- input ----------------------------------------------------------------------------------------------

    private List<String> ids(List<T> items) {
        return items.stream().map(cfg.idOf).toList();
    }

    @Override
    protected void clickRow(int index, ListModel.Row<T> row, Rect r, MouseButtonEvent event) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return;
        double mx = event.x();
        double my = event.y();
        if (row instanceof ListModel.Group<T> grp) {
            List<Rect> acts = actionRects(r, true);
            List<T> members = model.groupMembers(grp.id());
            for (int i = 0; i < acts.size(); i++) {
                if (!acts.get(i).contains(mx, my)) continue;
                clickSound();
                if (i < cfg.groupActions.size()) cfg.groupActions.get(i).run().accept(grp.id(), members);
                else cfg.selection.toggleGroup(ids(members));
                changed();
                return;
            }
            clickSound();
            model.toggleCollapsed(grp.id());
            changed();
            return;
        }
        T item = ((ListModel.Item<T>) row).item();
        List<Integer> shown = shownActions(item);
        List<Rect> acts = itemActionRects(r, shown);
        for (int i = 0; i < acts.size(); i++) {
            RowAction<T> a = cfg.actions.get(shown.get(i));
            if (acts.get(i).contains(mx, my)) {
                if (a.enabled().test(item)) {
                    clickSound();
                    a.run().accept(item);
                    changed();
                }
                return;
            }
        }
        if (selectMode()) {
            cfg.selection.toggle(cfg.idOf.apply(item));
            changed();
        } else if (cfg.onActivate != null) {
            clickSound();
            cfg.onActivate.accept(item);
        }
    }

    @Override
    protected void activate(ListModel.Row<T> row) {
        if (row instanceof ListModel.Group<T> grp) {
            model.toggleCollapsed(grp.id());
            changed();
        } else if (selectMode()) {
            cfg.selection.toggle(cfg.idOf.apply(((ListModel.Item<T>) row).item()));
            changed();
        } else if (cfg.onActivate != null) {
            cfg.onActivate.accept(((ListModel.Item<T>) row).item());
        }
    }

    private void changed() {
        refreshRows();
        cfg.onChanged.run();
    }
}
