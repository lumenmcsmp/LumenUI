package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.ApiStatus;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.logic.TreeModel;
import dev.lumenmc.ui.theme.Colors;
import dev.lumenmc.ui.theme.Palette;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Expandable tree. Click the arrow (or press Enter) to expand/collapse a branch, click a label to select it. */
@ApiStatus.Experimental
public final class Tree<T> extends RowsWidget<TreeModel.Row<T>> {
    private static final int INDENT = 12;
    private static final int PAD = 4;

    private final TreeModel<T> model;
    private final Function<T, Component> label;
    private @Nullable Consumer<T> onSelect;
    private @Nullable String selectedId;

    public Tree(int x, int y, int w, int h, int rowH, Scroller scroller, Paginator pager, TreeModel<T> model,
                Function<T, Component> label) {
        super(x, y, w, h, rowH, false, scroller, pager);
        this.model = model;
        this.label = label;
        refreshRows();
    }

    public Tree<T> onSelect(Consumer<T> onSelect) {
        this.onSelect = onSelect;
        return this;
    }

    public void refreshRows() {
        setRows(model.rows());
    }

    @Override
    protected Component describe(TreeModel.Row<T> row) {
        Component out = Component.empty().append(label.apply(row.node().data()));
        if (!row.node().children().isEmpty()) out = out.copy().append(", ")
                    .append(Component.translatable(row.expanded() ? "lumenui.narrator.expanded" : "lumenui.narrator.collapsed"));
        return out;
    }

    @Override
    protected void renderRow(GuiGraphicsExtractor g, Font font, TreeModel.Row<T> row, Rect r, boolean hovered,
                             boolean cursor, Palette p) {
        boolean selected = row.node().id().equals(selectedId);
        if (selected) g.fill(r.x(), r.y(), r.right(), r.bottom(), p.rowSelected());
        else if (hovered) g.fill(r.x(), r.y(), r.right(), r.bottom(), Colors.withAlpha(p.rowHover(), 0x28));
        int x = r.x() + PAD + row.depth() * INDENT;
        int ty = r.centerY() - font.lineHeight / 2;
        if (row.hasChildren()) g.text(font, row.expanded() ? "v" : ">", x, ty, p.textMuted());
        g.text(font, label.apply(row.node().data()), x + INDENT, ty, p.text());
        if (cursor) g.outline(r.x(), r.y(), r.w(), r.h(), p.accent());
    }

    private void toggle(TreeModel.Row<T> row) {
        model.toggle(row.node().id());
        refreshRows();
    }

    @Override
    protected void clickRow(int index, TreeModel.Row<T> row, Rect r, MouseButtonEvent event) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return;
        int arrowRight = r.x() + PAD + row.depth() * INDENT + INDENT;
        if (row.hasChildren() && event.x() < arrowRight) {
            clickSound();
            toggle(row);
            return;
        }
        select(row);
    }

    private void select(TreeModel.Row<T> row) {
        selectedId = row.node().id();
        if (onSelect != null) onSelect.accept(row.node().data());
    }

    @Override
    protected void activate(TreeModel.Row<T> row) {
        if (row.hasChildren()) toggle(row);
        else select(row);
    }
}
