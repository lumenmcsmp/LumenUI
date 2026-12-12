package dev.lumenmc.ui.config;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Row;
import dev.lumenmc.ui.layout.UiLayout;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.screen.LumenScreen;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.widget.SearchBox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Searchable, scrollable options screen with section headers and a reset button per option. Built by
 * {@link ConfigBuilder}. Widgets are created once and moved when scrolling or searching, so typing in the search box
 * never loses focus.
 */
public final class ConfigScreen extends LumenScreen {
    private static final int HEADER_H = 20;
    private static final int ITEM_H = 24;
    private static final int RESET_W = 20;
    private static final int BAR_W = 6;

    private final List<ConfigEntry> entries;
    private final Runnable onSave;
    private final Scroller scroller = new Scroller();
    private String query = "";

    private final List<AbstractWidget> widgets = new ArrayList<>();
    private final List<Button> resets = new ArrayList<>();
    private List<ConfigRows.Placed> placed = List.of();
    private Rect viewport = new Rect(0, 0, 0, 0);
    private boolean draggingBar;
    private int dragGrab;

    ConfigScreen(Component title, @Nullable Screen parent, List<ConfigEntry> entries, Runnable onSave) {
        super(title, parent);
        this.entries = entries;
        this.onSave = onSave;
    }

    /** Search text of every option (label + tooltip), so the hub can tell which mod has which setting. */
    public List<String> optionTexts() {
        List<String> out = new ArrayList<>();
        for (ConfigEntry e : entries) out.add(e.searchText());
        return out;
    }

    @Override
    protected void init() {
        UiLayout l = layout();
        int bh = theme().buttonHeight();
        int searchY = TITLE_Y + font.lineHeight + 8;
        addRenderableWidget(new SearchBox(font, l.left(), searchY, l.width(), bh,
                Component.translatable("lumenui.config.search"), query, v -> {
                    query = v;
                    scroller.scrollTo(0);
                    relayout();
                }));
        int top = searchY + bh + 6;
        int bottom = l.footerY() - 6;
        viewport = new Rect(l.left(), top, l.width(), Math.max(0, bottom - top));
        scroller.setViewport(viewport.h());

        widgets.clear();
        resets.clear();
        int controlW = l.width() - RESET_W - 4 - BAR_W - 2;
        for (ConfigEntry e : entries) {
            AbstractWidget w = e.createWidget(this, font, controlW);
            widgets.add(addRenderableWidget(w));
            Button reset = Button.builder(Component.literal("↺"), b -> {
                e.reset();
                rebuildWidgets();
            }).bounds(0, 0, RESET_W, bh).build();
            reset.setTooltip(Tooltip.create(Component.translatable("lumenui.config.reset")));
            resets.add(addRenderableWidget(reset));
        }

        List<Rect> footer = Row.split(new Rect(l.left(), l.footerY(), l.width(), bh), 2, theme().gap());
        addRenderableWidget(Button.builder(Component.translatable("lumenui.config.reset_all"), b -> {
            for (ConfigEntry e : entries) e.reset();
            rebuildWidgets();
        }).bounds(footer.get(0).x(), footer.get(0).y(), footer.get(0).w(), bh).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(footer.get(1).x(), footer.get(1).y(), footer.get(1).w(), bh).build());
        relayout();
    }

    /** Applies the search filter and the scroll offset to every entry widget. */
    private void relayout() {
        List<ConfigRows.Row> rows = ConfigRows.flatten(entries, query);
        placed = ConfigRows.place(rows, h -> ConfigRows.headerHeight(HEADER_H, headerLines(h.section()).size(), font.lineHeight + 1),
                ITEM_H);
        scroller.setContent(ConfigRows.totalHeight(placed));
        for (int i = 0; i < entries.size(); i++) {
            setShown(i, false, 0);
        }
        for (ConfigRows.Placed p : placed) {
            if (p.row() instanceof ConfigRows.Item item) {
                int y = viewport.y() + p.y() - scroller.offset();
                boolean inside = y >= viewport.y() && y + ITEM_H <= viewport.bottom();
                setShown(entries.indexOf(item.entry()), inside, y);
            }
        }
    }

    private List<FormattedCharSequence> headerLines(String section) {
        return font.split(Component.literal(section), viewport.w() - BAR_W - 2);
    }

    private void setShown(int index, boolean shown, int y) {
        AbstractWidget w = widgets.get(index);
        Button reset = resets.get(index);
        w.visible = shown;
        w.active = shown;
        reset.visible = shown;
        reset.active = shown && !entries.get(index).isDefault();
        if (shown) {
            w.setX(viewport.x());
            w.setY(y + 2);
            reset.setX(viewport.x() + w.getWidth() + 4);
            reset.setY(y + 2);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        // Reset buttons enable themselves once the value differs from the default.
        for (int i = 0; i < widgets.size(); i++) {
            if (widgets.get(i).visible) resets.get(i).active = !entries.get(i).isDefault();
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
        Palette p = palette();
        g.enableScissor(viewport.x(), viewport.y(), viewport.right(), viewport.bottom());
        for (ConfigRows.Placed pl : placed) {
            if (pl.row() instanceof ConfigRows.Header h) {
                int y = viewport.y() + pl.y() - scroller.offset();
                if (y + pl.height() > viewport.y() && y < viewport.bottom()) {
                    List<FormattedCharSequence> lines = headerLines(h.section());
                    for (int i = 0; i < lines.size(); i++) {
                        g.text(font, lines.get(i), viewport.x(), y + 8 + i * (font.lineHeight + 1), p.textMuted());
                    }
                    if (lines.size() == 1) {
                        g.fill(viewport.x() + font.width(h.section()) + 6, y + 12, viewport.right() - BAR_W - 2, y + 13,
                                p.panel());
                    }
                }
            }
        }
        g.disableScissor();
        if (placed.isEmpty()) {
            g.centeredText(font, Component.translatable("lumenui.config.no_match"), width / 2,
                    viewport.y() + 12, p.textDim());
        }
        if (scroller.needsBar()) {
            int bx = viewport.right() - BAR_W;
            g.fill(bx, viewport.y(), bx + BAR_W, viewport.bottom(), p.panel());
            int th = scroller.thumbHeight(viewport.h());
            int ty = viewport.y() + scroller.thumbY(viewport.h());
            g.fill(bx, ty, bx + BAR_W, ty + th, draggingBar ? p.accent() : p.textDim());
        }
    }

    private boolean onBar(double mx, double my) {
        return scroller.needsBar() && mx >= viewport.right() - BAR_W && mx < viewport.right()
                && my >= viewport.y() && my < viewport.bottom();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && onBar(event.x(), event.y())) {
            int thumbTop = viewport.y() + scroller.thumbY(viewport.h());
            int th = scroller.thumbHeight(viewport.h());
            boolean onThumb = event.y() >= thumbTop && event.y() < thumbTop + th;
            dragGrab = onThumb ? (int) event.y() - thumbTop : th / 2;
            draggingBar = true;
            dragBar(event.y());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void dragBar(double my) {
        int thumbTop = (int) my - dragGrab - viewport.y();
        scroller.scrollTo(scroller.offsetForThumb(viewport.h(), thumbTop));
        relayout();
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (draggingBar) {
            dragBar(event.y());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingBar = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (viewport.contains(mx, my) && scroller.needsBar()) {
            scroller.scrollBy(-(int) Math.signum(sy) * ITEM_H);
            relayout();
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    protected void onLeave() {
        onSave.run();
    }
}
