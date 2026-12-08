package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.ApiStatus;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Row;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.logic.TableModel;
import dev.lumenmc.ui.theme.Colors;
import dev.lumenmc.ui.theme.Palette;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/** Table with a header row: click a sortable column header to sort, click again to flip the direction. */
@ApiStatus.Experimental
public final class Table<T> extends RowsWidget<T> {
    /** A column: {@code weight} is its share of the width; a null {@code sort} makes it unsortable. */
    public record Column<T>(String id, Component title, int weight, Function<T, Component> cell,
                            @Nullable Comparator<T> sort) {
    }

    private static final int HEADER_H = 14;
    private static final int PAD = 4;

    private final List<Column<T>> columns;
    private final TableModel<T> model;
    private List<T> items = List.of();
    private @Nullable Consumer<T> onActivate;

    public Table(int x, int y, int w, int h, int rowH, boolean paged, Scroller scroller, Paginator pager,
                 List<Column<T>> columns, TableModel<T> model) {
        super(x, y, w, h, rowH, paged, scroller, pager);
        this.columns = columns;
        this.model = model;
        setHeaderHeight(HEADER_H);
    }

    /** Sort state keyed by the columns' ids. Keep it across screen rebuilds and pass it back in. */
    public static <T> TableModel<T> modelFor(List<Column<T>> columns) {
        Map<String, Comparator<T>> sorts = new HashMap<>();
        for (Column<T> c : columns) if (c.sort() != null) sorts.put(c.id(), c.sort());
        return new TableModel<>(sorts);
    }

    public Table<T> onActivate(Consumer<T> onActivate) {
        this.onActivate = onActivate;
        return this;
    }

    public void setItems(List<T> items) {
        this.items = items;
        setRows(model.sorted(items));
    }

    private List<Rect> cells(Rect area) {
        return Row.weighted(area, 0, columns.stream().mapToInt(Column::weight).toArray());
    }

    @Override
    protected void renderHeader(GuiGraphicsExtractor g, Font font, Rect r, int mx, int my, Palette p) {
        g.fill(r.x(), r.y(), r.right(), r.bottom(), p.panel());
        List<Rect> cells = cells(r);
        for (int i = 0; i < columns.size(); i++) {
            Column<T> c = columns.get(i);
            Rect cell = cells.get(i);
            boolean sortable = c.sort() != null;
            if (sortable && cell.contains(mx, my)) g.fill(cell.x(), cell.y(), cell.right(), cell.bottom(), p.panelAlt());
            Component title = c.title();
            if (c.id().equals(model.sortId())) {
                title = Component.empty().append(title).append(model.ascending() ? " ^" : " v");
            }
            g.text(font, title, cell.x() + PAD, cell.centerY() - font.lineHeight / 2, sortable ? p.text() : p.textMuted());
        }
    }

    @Override
    protected boolean clickHeader(double mx, double my) {
        List<Rect> cells = cells(headerRect());
        for (int i = 0; i < columns.size(); i++) {
            if (cells.get(i).contains(mx, my) && model.clickHeader(columns.get(i).id())) {
                clickSound();
                setRows(model.sorted(items));
                return true;
            }
        }
        return false;
    }

    @Override
    protected Component describe(T row) {
        net.minecraft.network.chat.MutableComponent out = Component.empty();
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) out.append(", ");
            out.append(columns.get(i).title()).append(" ").append(columns.get(i).cell().apply(row));
        }
        return out;
    }

    @Override
    protected void renderRow(GuiGraphicsExtractor g, Font font, T row, Rect r, boolean hovered, boolean cursor, Palette p) {
        if (hovered) g.fill(r.x(), r.y(), r.right(), r.bottom(), Colors.withAlpha(p.rowHover(), 0x28));
        List<Rect> cells = cells(r);
        for (int i = 0; i < columns.size(); i++) {
            Rect cell = cells.get(i);
            g.enableScissor(cell.x(), cell.y(), cell.right() - 2, cell.bottom());
            g.text(font, columns.get(i).cell().apply(row), cell.x() + PAD, cell.centerY() - font.lineHeight / 2, p.text());
            g.disableScissor();
        }
        if (cursor) g.outline(r.x(), r.y(), r.w(), r.h(), p.accent());
    }

    @Override
    protected void clickRow(int index, T row, Rect r, MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && onActivate != null) {
            clickSound();
            onActivate.accept(row);
        }
    }

    @Override
    protected void activate(T row) {
        if (onActivate != null) onActivate.accept(row);
    }
}
