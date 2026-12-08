package dev.lumenmc.ui.demo;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.dialog.ChoiceDialog;
import dev.lumenmc.ui.dialog.ConfirmDialog;
import dev.lumenmc.ui.dialog.ItemPicker;
import dev.lumenmc.ui.dialog.TextPrompt;
import dev.lumenmc.ui.layout.Column;
import dev.lumenmc.ui.layout.Grid;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.UiLayout;
import dev.lumenmc.ui.logic.Search;
import dev.lumenmc.ui.logic.SliderMapping;
import dev.lumenmc.ui.screen.LumenScreen;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.feedback.Toasts;
import dev.lumenmc.ui.feedback.Tooltips;
import dev.lumenmc.ui.logic.ScaleHelper;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.gui.components.Button;
import dev.lumenmc.ui.widget.ColorPicker;
import dev.lumenmc.ui.widget.Dropdown;
import dev.lumenmc.ui.widget.KeybindButton;
import dev.lumenmc.ui.widget.SearchBox;
import dev.lumenmc.ui.widget.Slider;
import dev.lumenmc.ui.widget.TabBar;
import dev.lumenmc.ui.widget.Widgets;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Component gallery: one tab per group of components. Each phase adds its own tabs. */
public class GalleryScreen extends LumenScreen {
    private record Swatch(String name, int color) {
    }

    private static final List<String> FRUIT = List.of("Apple", "Apricot", "Banana", "Blueberry", "Cherry", "Grape",
            "Lemon", "Mango", "Orange", "Peach", "Pear", "Plum", "Strawberry", "Watermelon");
    private static final List<String> TAB_NAMES = List.of("Basics", "Pickers", "Config", "Lists", "Feedback", "Theme");

    // Demo state survives reopening so you can check that values persist.
    private static int tab = 0;
    private static boolean flag = true;
    private static String mode = "Normal";
    private static double size = 1.0;
    private static double distance = 100;
    private static int color = 0x55AAFF;
    private static String fruit = "Mango";
    private static String search = "";
    private static InputConstants.Key key = InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_J);

    public GalleryScreen(@Nullable Screen parent) {
        super(Component.translatable("lumenui-demo.gallery.title"), parent);
    }

    @Override
    protected void init() {
        UiLayout l = layout();
        Rect area = contentArea();
        int bh = theme().buttonHeight();
        addRenderableWidget(new TabBar(l.left(), area.y(), l.width(), bh,
                TAB_NAMES.stream().map(n -> (Component) Component.literal(n)).toList(), tab, i -> {
                    tab = i;
                    rebuildWidgets();
                }));
        Column col = new Column(new Rect(l.left(), area.y() + bh + 8, l.width(), area.h()), 4);
        switch (tab) {
            case 0 -> basics(col, l.width(), bh);
            case 1 -> pickers(col, l.width(), bh);
            case 2 -> config(col, l.width(), bh);
            case 3 -> lists(col, l.width(), bh);
            case 4 -> feedback(col, l.width(), bh);
            default -> theme(col, l.width(), bh);
        }
        addDoneButton();
    }

    private void basics(Column col, int w, int bh) {
        Rect r = col.next(bh);
        addRenderableWidget(Widgets.toggle(r.x(), r.y(), w, Component.literal("Toggle"),
                Component.literal("Flips on click"), () -> flag, v -> flag = v));
        r = col.next(bh);
        addRenderableWidget(Widgets.cycle(r.x(), r.y(), w, Component.literal("Mode (shift = back)"), null,
                List.of("Normal", "Bold", "Extra bold"), () -> mode, v -> mode = v, Component::literal));
        r = col.next(bh);
        addRenderableWidget(new Slider(r.x(), r.y(), w, Component.literal("Size"),
                SliderMapping.centered(0.1, 1.0, 4.0, 0.05), size, v -> Component.literal(String.format("%.2fx", v)),
                v -> size = v));
        r = col.next(bh);
        addRenderableWidget(new Slider(r.x(), r.y(), w, Component.literal("Hide closer than"),
                SliderMapping.inverted(0, 500, 5), distance,
                v -> v == 0 ? Component.literal("Off") : Component.literal((int) v + " blocks"), v -> distance = v));
        r = col.next(bh);
        addRenderableWidget(new KeybindButton(r.x(), r.y(), w, Component.literal("Gallery key"), () -> key,
                k -> key = k, k -> k.equals(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_G))));
    }

    private void pickers(Column col, int w, int bh) {
        Rect r = col.next(bh);
        addRenderableWidget(ColorPicker.button(this, r.x(), r.y(), w, bh, Component.literal("Color"), () -> color,
                v -> color = v));
        r = col.next(bh);
        addRenderableWidget(Dropdown.button(this, r.x(), r.y(), w, bh, Component.literal("Fruit: "),
                FRUIT.stream().map(f -> new Dropdown.Option<>((Component) Component.literal(f), f)).toList(), fruit,
                v -> fruit = v));
        r = col.next(bh);
        addRenderableWidget(new SearchBox(this.font, r.x(), r.y(), w, bh, Component.literal("Search fruit (right-click clears)"),
                search, v -> search = v));
    }

    private void config(Column col, int w, int bh) {
        Rect r = col.next(bh);
        addRenderableWidget(Widgets.plain(r.x(), r.y(), w, Component.literal("Open demo config screen"),
                Component.literal("ConfigBuilder: sections, search, scroll, per-option reset"),
                b -> open(DemoConfig.screen(this))));
    }

    private void lists(Column col, int w, int bh) {
        Object[][] buttons = {
                {"Waypoint manager (scroll)", (Runnable) () -> open(DemoLists.waypoints(this, false))},
                {"Waypoint manager (paged)", (Runnable) () -> open(DemoLists.waypoints(this, true))},
                {"Table + Tree", (Runnable) () -> open(new StructureScreen(this))},
                {"Confirm dialog", (Runnable) () -> ConfirmDialog.open(this, "Delete everything", "This cannot be undone. Really delete all 14 waypoints?", "Delete", true, () -> { })},
                {"Text prompt", (Runnable) () -> TextPrompt.open(this, "Name it", "My waypoint", v -> { })},
                {"Choice dialog", (Runnable) () -> open(new ChoiceDialog<>(this, Component.literal("Export"), Component.literal("Where should it go?"),
                        List.of(new ChoiceDialog.Choice<>(Component.literal("Clipboard"), "clip"), new ChoiceDialog.Choice<>(Component.literal("File"), "file")), v -> { }))},
                {"Item picker", (Runnable) () -> open(new ItemPicker(this, id -> { }))},
        };
        for (Object[] b : buttons) {
            Rect r = col.next(bh);
            addRenderableWidget(Widgets.plain(r.x(), r.y(), w, Component.literal((String) b[0]), null, x -> ((Runnable) b[1]).run()));
        }
    }

    private void feedback(Column col, int w, int bh) {
        Object[][] toasts = {
                {"Info toast", Toasts.Kind.INFO}, {"Success toast", Toasts.Kind.SUCCESS},
                {"Warning toast", Toasts.Kind.WARN}, {"Error toast", Toasts.Kind.ERROR},
        };
        for (Object[] t : toasts) {
            Rect r = col.next(bh);
            Toasts.Kind kind = (Toasts.Kind) t[1];
            addRenderableWidget(Widgets.plain(r.x(), r.y(), w, Component.literal((String) t[0]), null,
                    b -> Toasts.show(kind, Component.literal(kind.name().toLowerCase()), Component.literal("Click again after 2 s to repeat"))));
        }
        Rect r = col.next(bh);
        Button rich = Widgets.plain(r.x(), r.y(), w, Component.literal("Hover me: rich tooltip"), null, b -> { });
        rich.setTooltip(Tooltips.builder().title("Quick stack").line("Moves matching items into nearby chests.")
                .good("3 chests in range").warn("Shulker boxes are skipped").bad("Offhand is locked").hint("Shift: include hotbar").build());
        addRenderableWidget(rich);
        var win = net.minecraft.client.Minecraft.getInstance().getWindow();
        int max = ScaleHelper.maxScaleFor(win.getWidth(), win.getHeight(), 427, 240);
        Rect info = col.next(bh);
        addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(info.x(), info.y(), w, bh,
                Component.literal("GUI scale " + win.getGuiScale() + ", largest that fits 427x240: " + max), font));
        Rect chk = col.next(bh);
        addRenderableWidget(Widgets.plain(chk.x(), chk.y(), w, Component.literal("Accessibility checklist"), null,
                b -> open(new A11yScreen(this))));
        Rect hint = col.next(bh);
        addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(hint.x(), hint.y(), w, bh,
                Component.literal("Tab / Shift+Tab move focus; arrows work in lists and tabs."), font));
    }

    private void theme(Column col, int w, int bh) {
        Rect r = col.next(bh);
        addRenderableWidget(Widgets.plain(r.x(), r.y(), w, Component.literal("Theme: " + ThemeRegistry.current().id()), null,
                b -> {
                    ThemeRegistry.cycle();
                    rebuildWidgets();
                }));
    }

    private List<Swatch> swatches() {
        Palette p = palette();
        return List.of(new Swatch("text", p.text()), new Swatch("muted", p.textMuted()), new Swatch("dim", p.textDim()),
                new Swatch("panel", p.panel()), new Swatch("panelAlt", p.panelAlt()), new Swatch("popup", p.popupFill()),
                new Swatch("border", p.popupBorder()), new Swatch("hover", p.rowHover()),
                new Swatch("selected", p.rowSelected()), new Swatch("accent", p.accent()),
                new Swatch("positive", p.positive()), new Swatch("negative", p.negative()),
                new Swatch("warning", p.warning()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        UiLayout l = layout();
        Rect area = contentArea();
        int bh = theme().buttonHeight();
        int top = area.y() + bh + 8 + (bh + 4) * (tab == 5 || tab == 2 ? 1 : tab == 1 ? 3 : 5) + 4;
        Rect below = new Rect(l.left(), top, l.width(), Math.max(0, area.bottom() - top));
        if (tab == 1) {
            List<String> shown = FRUIT.stream().filter(f -> Search.matches(search, f)).toList();
            String text = shown.isEmpty() ? "No match" : String.join(", ", shown);
            g.textWithWordWrap(font, Component.literal(text), below.x(), below.y(), below.w(), palette().textMuted());
            g.text(font, "Picked: " + fruit + "   Color: #" + String.format("%06X", color), below.x(),
                    below.y() + 30, palette().text());
        }
        if (tab == 5) {
            int gap = 12;
            int cellW = (below.w() - gap * 3) / 4;
            List<Swatch> sw = swatches();
            List<Rect> cells = Grid.fixed(below, sw.size(), cellW, 26, gap);
            for (int i = 0; i < sw.size(); i++) {
                Rect c = cells.get(i);
                if (c.bottom() > below.bottom()) break;
                g.fill(c.x(), c.y(), c.right(), c.bottom(), palette().popupBorder());
                g.fill(c.x() + 1, c.y() + 1, c.right() - 1, c.bottom() - 1, sw.get(i).color());
                g.text(font, sw.get(i).name(), c.x() + 3, c.bottom() + 2, palette().textMuted());
            }
        }
    }
}
