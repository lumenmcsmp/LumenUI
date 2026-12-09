package dev.lumenmc.ui.screen;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Row;
import dev.lumenmc.ui.layout.UiLayout;
import dev.lumenmc.ui.logic.ListModel;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.logic.Selection;
import dev.lumenmc.ui.widget.Dropdown;
import dev.lumenmc.ui.widget.ListView;
import dev.lumenmc.ui.widget.SearchBox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Ready-made manager screen over a list of {@code T}: search box, sort dropdown, filter dropdowns, optional groups,
 * multi-select with bulk actions, scroll or pages, and extra footer buttons. Build it with {@link #builder}. Search,
 * sort, filters, collapsed groups, selection and page survive window resizes and returning from dialogs.
 */
public final class ListScreen<T> extends LumenScreen {
    public record SortOption<T>(Component label, Comparator<T> comparator) {
    }

    public record FilterChoice<T>(Component label, Predicate<T> test) {
    }

    /** A dropdown of choices; the first choice is the default and normally accepts everything. */
    public record Filter<T>(Component label, List<FilterChoice<T>> choices) {
    }

    /** A filter whose choices are read again every time the screen builds (folders that came and went). */
    private record FilterSource<T>(Component label, Supplier<List<FilterChoice<T>>> choices) {
    }

    public record BulkAction<T>(Component label, Consumer<List<T>> run) {
    }

    public record ExtraButton(Component label, Runnable run) {
    }

    private final Supplier<List<T>> source;
    private final Function<T, String> searchText;
    private final ListView.Config<T> viewCfg;
    private final List<SortOption<T>> sorts;
    private final List<FilterSource<T>> filters;
    private final List<BulkAction<T>> bulk;
    private final List<ExtraButton> extras;
    private final boolean paged;
    private final int rowH;
    private final @Nullable Consumer<Collection<String>> onCollapsed;

    // State that outlives init().
    private final ListModel<T> model;
    private final Scroller scroller = new Scroller();
    private final Paginator pager = new Paginator();
    private final Selection<String> selection;
    private final int[] filterIndex;
    private int sortIndex;
    private final java.util.function.@Nullable IntConsumer onSort;
    private final @Nullable Component emptyText;
    private final int extrasPerRow;
    private String query = "";

    private @Nullable ListView<T> view;
    private @Nullable Button prevBtn;
    private @Nullable Button nextBtn;
    /** One button per bulk action while selecting; their labels carry the live count. */
    private final List<Button> bulkButtons = new ArrayList<>();

    private ListScreen(Builder<T> b, @Nullable Screen parent) {
        super(b.title, parent);
        this.source = b.source;
        this.searchText = b.searchText;
        this.viewCfg = b.cfg;
        this.sorts = List.copyOf(b.sorts);
        this.filters = List.copyOf(b.filters);
        this.bulk = List.copyOf(b.bulk);
        this.extras = List.copyOf(b.extras);
        this.onSort = b.onSort;
        this.emptyText = b.emptyText;
        this.extrasPerRow = Math.max(1, b.extrasPerRow);
        this.sortIndex = Math.max(0, Math.min(Math.max(0, b.sorts.size() - 1), b.initialSort));
        this.paged = b.paged;
        this.rowH = b.rowH;
        this.onCollapsed = b.onCollapsed;
        this.selection = b.selection;
        this.filterIndex = new int[filters.size()];
        this.model = new ListModel<>(searchText);
        if (b.groupOf != null) model.setGrouping(b.groupOf, b.groupOrder);
        model.setCollapsed(b.initialCollapsed);
        viewCfg.selection = selection;
        viewCfg.groupLabel = b.groupLabel;
        viewCfg.onChanged = this::afterChange;
        applyModel();
    }

    public static <T> Builder<T> builder(Component title, Supplier<List<T>> source, Function<T, String> idOf,
                                         Function<T, String> searchText) {
        return new Builder<>(title, source, idOf, searchText);
    }

    // ---- state → model ---------------------------------------------------------------------------------------

    private void applyModel() {
        List<T> items = source.get();
        model.setItems(items);
        model.setQuery(query);
        if (!sorts.isEmpty()) model.setSort(sorts.get(sortIndex).comparator());
        Predicate<T> all = t -> true;
        for (int i = 0; i < filters.size(); i++) {
            List<FilterChoice<T>> choices = filters.get(i).choices().get();
            if (choices.isEmpty()) continue;
            filterIndex[i] = Math.max(0, Math.min(choices.size() - 1, filterIndex[i]));
            all = all.and(choices.get(filterIndex[i]).test());
        }
        model.setFilter(all);
        selection.retainOnly(items.stream().map(viewCfg.idOf).toList());
        if (view != null) view.refreshRows();
    }

    /** Items that pass the search, sort and filters right now (for "export shown", "show all" and similar buttons). */
    public List<T> shownItems() {
        return model.filteredItems();
    }

    /** Re-reads the source and redraws; call it after changing the underlying data from outside. */
    public void refresh() {
        applyModel();
    }

    private void afterChange() {
        // Actions may have changed the data, a button may have toggled select mode or the selection.
        applyModel();
        if (onCollapsed != null) onCollapsed.accept(model.collapsedGroups());
        updateButtons();
    }

    // ---- widgets ---------------------------------------------------------------------------------------------

    @Override
    protected void init() {
        applyModel(); // sort/filter choices may have changed while a dropdown was open
        UiLayout l = layout();
        int bh = theme().buttonHeight();
        int gap = theme().gap();
        int controlsY = TITLE_Y + font.lineHeight + 6;

        int[] weights = new int[1 + (sorts.isEmpty() ? 0 : 1) + filters.size()];
        java.util.Arrays.fill(weights, 1);
        weights[0] = 1;
        List<Rect> cells = Row.weighted(new Rect(l.left(), controlsY, l.width(), bh), gap, weights);
        int ci = 0;
        Rect sr = cells.get(ci++);
        addRenderableWidget(new SearchBox(font, sr.x(), sr.y(), sr.w(), bh, Component.translatable("lumenui.list.search"),
                query, v -> {
                    query = v;
                    pager.setPage(0);
                    scroller.scrollTo(0);
                    applyModel();
                }));
        if (!sorts.isEmpty()) {
            Rect r = cells.get(ci++);
            List<Dropdown.Option<Integer>> options = new ArrayList<>();
            for (int i = 0; i < sorts.size(); i++) options.add(new Dropdown.Option<>(sorts.get(i).label(), i));
            addRenderableWidget(Dropdown.button(this, r.x(), r.y(), r.w(), bh, Component.translatable("lumenui.list.sort"),
                    options, sortIndex, i -> {
                        sortIndex = i;
                        if (onSort != null) onSort.accept(i);
                    }));
        }
        for (int f = 0; f < filters.size(); f++) {
            Rect r = cells.get(ci++);
            FilterSource<T> filter = filters.get(f);
            List<FilterChoice<T>> choices = filter.choices().get();
            List<Dropdown.Option<Integer>> options = new ArrayList<>();
            for (int i = 0; i < choices.size(); i++) {
                options.add(new Dropdown.Option<>(choices.get(i).label(), i));
            }
            int fi = f;
            addRenderableWidget(Dropdown.button(this, r.x(), r.y(), r.w(), bh, Component.empty().append(filter.label())
                    .append(": "), options, filterIndex[f], i -> {
                filterIndex[fi] = i;
                pager.setPage(0);
            }));
        }

        int footer2Y = l.footerY();
        int footer1Y = footer2Y - bh - 4;

        // Footer buttons: select toggle, bulk actions, extra buttons. They wrap onto rows above the first one.
        List<Component> labels = new ArrayList<>();
        List<Runnable> runs = new ArrayList<>();
        if (viewCfg.selection != null && !bulk.isEmpty()) {
            labels.add(Component.translatable(selection.mode() ? "lumenui.list.done_selecting" : "lumenui.list.select"));
            runs.add(() -> {
                selection.setMode(!selection.mode());
                rebuildWidgets();
            });
        }
        if (selection.mode()) {
            for (BulkAction<T> a : bulk) {
                labels.add(bulkLabel(a));
                runs.add(() -> {
                    List<T> picked = source.get().stream().filter(t -> selection.isSelected(viewCfg.idOf.apply(t))).toList();
                    if (!picked.isEmpty()) a.run().accept(picked);
                    applyModel();
                    rebuildWidgets();
                });
            }
        }
        for (ExtraButton e : extras) {
            labels.add(e.label());
            runs.add(e.run());
        }
        int footerRows = Math.max(1, (labels.size() + extrasPerRow - 1) / extrasPerRow);
        int listTop = controlsY + bh + 6;
        int listH = Math.max(rowH, footer1Y - (footerRows - 1) * (bh + 4) - 4 - listTop);
        view = addRenderableWidget(new ListView<>(l.left(), listTop, l.width(), listH, rowH, paged, scroller, pager, model,
                viewCfg));
        setInitialFocus(view);

        int x = l.left();
        int pageW = 0;
        if (paged) {
            prevBtn = addRenderableWidget(Button.builder(Component.literal("<"), b -> {
                pager.prev();
                updateButtons();
            }).bounds(x, footer1Y, 20, bh).build());
            nextBtn = addRenderableWidget(Button.builder(Component.literal(">"), b -> {
                pager.next();
                updateButtons();
            }).bounds(x + 22, footer1Y, 20, bh).build());
            pageW = 44 + 40;
        }
        bulkButtons.clear();
        int firstBulk = viewCfg.selection != null && !bulk.isEmpty() ? 1 : 0;
        int bulkEnd = selection.mode() ? firstBulk + bulk.size() : firstBulk;
        for (int row = 0; row < footerRows; row++) {
            int from = row * extrasPerRow;
            int to = Math.min(labels.size(), from + extrasPerRow);
            if (from >= to) break;
            int y = footer1Y - row * (bh + 4);
            int offset = row == 0 ? pageW : 0;
            Rect rest = new Rect(l.left() + offset, y, l.width() - offset, bh);
            int[] w = new int[to - from];
            java.util.Arrays.fill(w, 1);
            List<Rect> bc = Row.weighted(rest, gap, w);
            for (int i = from; i < to; i++) {
                Runnable run = runs.get(i);
                Button button = addRenderableWidget(Button.builder(labels.get(i), btn -> run.run())
                        .bounds(bc.get(i - from).x(), y, bc.get(i - from).w(), bh).build());
                if (i >= firstBulk && i < bulkEnd) bulkButtons.add(button);
            }
        }
        addDoneButton();
        updateButtons();
    }

    private Component bulkLabel(BulkAction<T> a) {
        return Component.empty().append(a.label()).append(" (" + selection.count() + ")");
    }

    private void updateButtons() {
        for (int i = 0; i < bulkButtons.size(); i++) {
            Component label = bulkLabel(bulk.get(i));
            if (!label.equals(bulkButtons.get(i).getMessage())) bulkButtons.get(i).setMessage(label);
        }
        if (prevBtn != null) prevBtn.active = pager.page() > 0;
        if (nextBtn != null) nextBtn.active = pager.page() < pager.pages() - 1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        updateButtons();
        super.extractRenderState(g, mouseX, mouseY, delta);
        UiLayout l = layout();
        int fy = l.footerY() - theme().buttonHeight() - 4;
        if (paged) {
            g.text(font, (pager.page() + 1) + "/" + pager.pages(), l.left() + 48, fy + 6, palette().textMuted());
        }
        if (model.filteredItems().isEmpty() && view != null) {
            g.centeredText(font, emptyText != null ? emptyText : Component.translatable("lumenui.list.empty"), width / 2, view.getY() + 14,
                    palette().textDim());
        }
    }

    // ---- builder ---------------------------------------------------------------------------------------------

    public static final class Builder<T> {
        private final Component title;
        private final Supplier<List<T>> source;
        private final Function<T, String> searchText;
        private final ListView.Config<T> cfg = new ListView.Config<>();
        private final List<SortOption<T>> sorts = new ArrayList<>();
        private final List<FilterSource<T>> filters = new ArrayList<>();
        private final List<BulkAction<T>> bulk = new ArrayList<>();
        private final List<ExtraButton> extras = new ArrayList<>();
        private final Selection<String> selection = new Selection<>();
        private boolean paged;
        private int rowH = 22;
        private int initialSort;
        private @Nullable Component emptyText;
        private java.util.function.@Nullable IntConsumer onSort;
        private int extrasPerRow = Integer.MAX_VALUE;
        private @Nullable Function<T, String> groupOf;
        private @Nullable Comparator<String> groupOrder;
        private Function<String, Component> groupLabel = id -> Component.literal(id.isEmpty() ? "-" : id);
        private Collection<String> initialCollapsed = List.of();
        private @Nullable Consumer<Collection<String>> onCollapsed;

        private Builder(Component title, Supplier<List<T>> source, Function<T, String> idOf,
                        Function<T, String> searchText) {
            this.title = title;
            this.source = source;
            this.searchText = searchText;
            cfg.idOf = idOf;
        }

        /** First line of every row. */
        public Builder<T> title(Function<T, Component> f) {
            cfg.title = f;
            return this;
        }

        public Builder<T> subtitle(Function<T, Component> f) {
            cfg.subtitle = f;
            return this;
        }

        public Builder<T> swatch(Function<T, Integer> rgb) {
            cfg.swatch = rgb;
            return this;
        }

        public Builder<T> icon(Function<T, net.minecraft.world.item.ItemStack> f) {
            cfg.icon = f;
            return this;
        }

        /** Small button at the right of every row. */
        public Builder<T> action(ListView.RowAction<T> a) {
            cfg.actions.add(a);
            return this;
        }

        /** Leave out row actions that are disabled for an item instead of drawing them greyed (more room for the title). */
        public Builder<T> hideDisabledActions() {
            cfg.hideDisabledActions = true;
            return this;
        }

        public Builder<T> groupAction(ListView.GroupAction<T> a) {
            cfg.groupActions.add(a);
            return this;
        }

        /** Click (or Enter) on a row. */
        public Builder<T> onActivate(Consumer<T> f) {
            cfg.onActivate = f;
            return this;
        }

        public Builder<T> sort(Component label, Comparator<T> comparator) {
            sorts.add(new SortOption<>(label, comparator));
            return this;
        }

        public Builder<T> filter(Filter<T> f) {
            filters.add(new FilterSource<>(f.label(), f::choices));
            return this;
        }

        /** Like {@link #filter} but the choices are asked again each time the screen is built. */
        public Builder<T> filter(Component label, Supplier<List<FilterChoice<T>>> choices) {
            filters.add(new FilterSource<>(label, choices));
            return this;
        }

        /** Sort option (index in the order added) selected when the screen opens, and a callback when the user picks one. */
        public Builder<T> sortState(int initial, java.util.function.IntConsumer onChange) {
            this.initialSort = initial;
            this.onSort = onChange;
            return this;
        }

        /** Text shown when nothing passes the filters. */
        public Builder<T> emptyText(Component text) {
            this.emptyText = text;
            return this;
        }

        /** At most this many extra buttons per footer row; more wrap onto extra rows above. */
        public Builder<T> extrasPerRow(int n) {
            this.extrasPerRow = n;
            return this;
        }

        /** Shown after pressing "Select": runs on the ticked rows. */
        public Builder<T> bulk(Component label, Consumer<List<T>> run) {
            bulk.add(new BulkAction<>(label, run));
            return this;
        }

        public Builder<T> extra(Component label, Runnable run) {
            extras.add(new ExtraButton(label, run));
            return this;
        }

        public Builder<T> groupBy(Function<T, String> groupOf, Function<String, Component> label,
                                  @Nullable Comparator<String> order) {
            this.groupOf = groupOf;
            this.groupLabel = label;
            this.groupOrder = order;
            return this;
        }

        /** Group ids that start collapsed, and a callback to persist them when the user toggles one. */
        public Builder<T> collapsed(Collection<String> initial, Consumer<Collection<String>> onChange) {
            this.initialCollapsed = initial;
            this.onCollapsed = onChange;
            return this;
        }

        /** Pages with "<" ">" buttons instead of a scrollbar. */
        public Builder<T> paged(boolean paged) {
            this.paged = paged;
            return this;
        }

        public Builder<T> rowHeight(int h) {
            this.rowH = h;
            return this;
        }

        public ListScreen<T> build(@Nullable Screen parent) {
            return new ListScreen<>(this, parent);
        }
    }
}
