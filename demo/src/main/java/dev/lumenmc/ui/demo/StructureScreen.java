package dev.lumenmc.ui.demo;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.UiLayout;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.logic.TableModel;
import dev.lumenmc.ui.logic.TreeModel;
import dev.lumenmc.ui.screen.LumenScreen;
import dev.lumenmc.ui.widget.Table;
import dev.lumenmc.ui.widget.Tree;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** Table (sortable columns) above, tree below. */
final class StructureScreen extends LumenScreen {
    private static final List<Table.Column<DemoData.Wp>> COLUMNS = List.of(
            new Table.Column<>("name", Component.literal("Name"), 3, w -> Component.literal(w.name),
                    Comparator.comparing(w -> w.name)),
            new Table.Column<>("folder", Component.literal("Folder"), 2, w -> Component.literal(w.folder.isEmpty() ? "-" : w.folder),
                    Comparator.comparing(w -> w.folder)),
            new Table.Column<>("x", Component.literal("X"), 1, w -> Component.literal(String.valueOf(w.x)),
                    Comparator.comparingInt(w -> w.x)),
            new Table.Column<>("z", Component.literal("Z"), 1, w -> Component.literal(String.valueOf(w.z)),
                    Comparator.comparingInt(w -> w.z)));
    private static final TableModel<DemoData.Wp> TABLE_MODEL = Table.modelFor(COLUMNS);
    private static final Scroller TABLE_SCROLL = new Scroller();
    private static final Scroller TREE_SCROLL = new Scroller();
    private static final TreeModel<String> TREE = new TreeModel<>();
    private String picked = "";

    static {
        TREE.setRoots(List.of(
                new TreeModel.Node<>("overworld", "Overworld", List.of(
                        new TreeModel.Node<>("ow-base", "Base"),
                        new TreeModel.Node<>("ow-mines", "Mines", List.of(new TreeModel.Node<>("iron", "Iron"),
                                new TreeModel.Node<>("diamonds", "Diamonds"))))),
                new TreeModel.Node<>("nether", "Nether", List.of(new TreeModel.Node<>("fortress", "Fortress"))),
                new TreeModel.Node<>("end", "The End")));
    }

    StructureScreen(@Nullable Screen parent) {
        super(Component.literal("Table + Tree"), parent);
    }

    @Override
    protected void init() {
        UiLayout l = layout();
        Rect area = contentArea();
        int half = (area.h() - 8) / 2;
        Table<DemoData.Wp> table = new Table<>(l.left(), area.y(), l.width(), half, 14, false, TABLE_SCROLL,
                new Paginator(), COLUMNS, TABLE_MODEL);
        table.onActivate(w -> picked = "Table: " + w.name);
        table.setItems(List.copyOf(DemoData.WAYPOINTS));
        addRenderableWidget(table);
        Tree<String> tree = new Tree<>(l.left(), area.y() + half + 8, l.width(), area.h() - half - 8, 14, TREE_SCROLL,
                new Paginator(), TREE, Component::literal);
        tree.onSelect(s -> picked = "Tree: " + s);
        addRenderableWidget(tree);
        addDoneButton();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.text(font, picked, layout().left() + layout().width() - font.width(picked), TITLE_Y, palette().textMuted());
    }
}
