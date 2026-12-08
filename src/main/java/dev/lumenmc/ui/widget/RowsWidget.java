package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import dev.lumenmc.ui.a11y.Narration;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Base for every widget that shows a vertical list of fixed-height rows (lists, tables, trees): hover, a keyboard
 * cursor, mouse wheel, and either a scrollbar or numbered pages. Subclasses draw rows and handle clicks.
 *
 * <p>The scroll and page state objects are passed in so a screen can keep them across {@code init()} rebuilds.
 */
public abstract class RowsWidget<R> extends AbstractWidget {
    protected static final int BAR_W = 6;

    protected final Scroller scroller;
    protected final Paginator pager;
    protected final int rowH;
    private final boolean paged;
    private int headerH;
    private List<R> rows = List.of();
    private int cursor = -1;
    /** Mouse position during the current render pass, for subclasses that draw hover states inside rows. */
    protected int mouseX;
    protected int mouseY;
    private boolean draggingBar;
    private int dragGrab;

    protected RowsWidget(int x, int y, int w, int h, int rowH, boolean paged, Scroller scroller, Paginator pager) {
        super(x, y, w, h, Component.empty());
        this.rowH = rowH;
        this.paged = paged;
        this.scroller = scroller;
        this.pager = pager;
    }

    // ---- data -----------------------------------------------------------------------------------------------

    public void setRows(List<R> rows) {
        this.rows = rows;
        cursor = Math.min(cursor, rows.size() - 1);
        sync();
    }

    protected List<R> rows() {
        return rows;
    }

    /** Space reserved above the rows for a header (tables). */
    protected void setHeaderHeight(int h) {
        this.headerH = h;
    }

    public boolean paged() {
        return paged;
    }

    public int page() {
        return pager.page();
    }

    public int pages() {
        return pager.pages();
    }

    public void nextPage() {
        pager.next();
    }

    public void prevPage() {
        pager.prev();
    }

    // ---- geometry -------------------------------------------------------------------------------------------

    private boolean hasBar() {
        return !paged && scroller.needsBar();
    }

    /** Area the rows are drawn in (below the header, left of the scrollbar). */
    protected Rect viewport() {
        int w = getWidth() - (hasBar() ? BAR_W + 2 : 0);
        return new Rect(getX(), getY() + headerH, Math.max(0, w), Math.max(0, getHeight() - headerH));
    }

    protected Rect headerRect() {
        return new Rect(getX(), getY(), getWidth() - (hasBar() ? BAR_W + 2 : 0), headerH);
    }

    private Rect barTrack() {
        return new Rect(getX() + getWidth() - BAR_W, getY() + headerH, BAR_W, Math.max(0, getHeight() - headerH));
    }

    /** Rows that fit the viewport (paged mode). */
    public int perPage() {
        return Math.max(1, (getHeight() - headerH) / rowH);
    }

    private void sync() {
        int vh = Math.max(0, getHeight() - headerH);
        pager.setPerPage(perPage());
        pager.setTotal(rows.size());
        scroller.setViewport(vh);
        scroller.setContent(rows.size() * rowH);
    }

    private int firstIndex() {
        return paged ? pager.from() : scroller.offset() / rowH;
    }

    private int lastIndexExclusive() {
        if (paged) return pager.to();
        return Math.min(rows.size(), (scroller.offset() + scroller.viewport() + rowH - 1) / rowH);
    }

    /** Screen rect of the row at {@code index} (may lie outside the viewport in scroll mode). */
    protected Rect rowRect(int index) {
        Rect vp = viewport();
        int y = paged ? vp.y() + (index - pager.from()) * rowH : vp.y() + index * rowH - scroller.offset();
        return new Rect(vp.x(), y, vp.w(), rowH);
    }

    protected int rowAt(double mx, double my) {
        Rect vp = viewport();
        if (!vp.contains(mx, my)) return -1;
        int i = paged ? pager.from() + (int) ((my - vp.y()) / rowH)
                : (int) ((my - vp.y() + scroller.offset()) / rowH);
        return i >= 0 && i < rows.size() && i < lastIndexExclusive() ? i : -1;
    }

    // ---- rendering ------------------------------------------------------------------------------------------

    protected abstract void renderRow(GuiGraphicsExtractor g, Font font, R row, Rect r, boolean hovered, boolean cursor,
                                      Palette p);

    protected void renderHeader(GuiGraphicsExtractor g, Font font, Rect r, int mouseX, int mouseY, Palette p) {
    }

    /** Clicks inside the header. Return true if handled. */
    protected boolean clickHeader(double mx, double my) {
        return false;
    }

    /** A row was clicked (left button). {@code r} is its screen rect. */
    protected void clickRow(int index, R row, Rect r, MouseButtonEvent event) {
    }

    /** Enter pressed on the keyboard cursor. */
    protected void activate(R row) {
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        sync();
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        Font font = Minecraft.getInstance().font;
        Palette p = ThemeRegistry.current().palette();
        if (headerH > 0) renderHeader(g, font, headerRect(), mouseX, mouseY, p);
        Rect vp = viewport();
        g.enableScissor(vp.x(), vp.y(), vp.right(), vp.bottom());
        int hover = rowAt(mouseX, mouseY);
        for (int i = firstIndex(); i < lastIndexExclusive(); i++) {
            Rect r = rowRect(i);
            renderRow(g, font, rows.get(i), r, i == hover, isFocused() && i == cursor, p);
        }
        g.disableScissor();
        if (hasBar()) {
            Rect t = barTrack();
            g.fill(t.x(), t.y(), t.right(), t.bottom(), p.panel());
            int th = scroller.thumbHeight(t.h());
            int ty = t.y() + scroller.thumbY(t.h());
            g.fill(t.x(), ty, t.right(), ty + th, draggingBar ? p.accent() : p.textDim());
        }
        if (isFocused()) g.outline(getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2, p.accent());
    }

    // ---- input ----------------------------------------------------------------------------------------------

    @Override
    public void playDownSound(SoundManager sounds) {
        // Rows play their own click sound only for real actions.
    }

    protected static void clickSound() {
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (hasBar() && barTrack().contains(mx, my)) {
            Rect t = barTrack();
            int thumbTop = t.y() + scroller.thumbY(t.h());
            int th = scroller.thumbHeight(t.h());
            dragGrab = my >= thumbTop && my < thumbTop + th ? (int) my - thumbTop : th / 2;
            draggingBar = true;
            dragBar(my);
            return;
        }
        if (headerH > 0 && headerRect().contains(mx, my) && clickHeader(mx, my)) return;
        int i = rowAt(mx, my);
        if (i >= 0) {
            cursor = i;
            clickRow(i, rows.get(i), rowRect(i), event);
        }
    }

    private void dragBar(double my) {
        Rect t = barTrack();
        scroller.scrollTo(scroller.offsetForThumb(t.h(), (int) my - dragGrab - t.y()));
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (draggingBar) dragBar(event.y());
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        draggingBar = false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (!isMouseOver(mx, my)) return false;
        int dir = -(int) Math.signum(sy);
        if (dir == 0) return false; // sideways scroll
        if (paged) {
            if (dir > 0) pager.next();
            else pager.prev();
        } else {
            scroller.scrollBy(dir * rowH * 2);
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int k = event.key();
        if (rows.isEmpty()) return super.keyPressed(event);
        if (k == InputConstants.KEY_DOWN || k == InputConstants.KEY_UP) {
            moveCursor(k == InputConstants.KEY_DOWN ? 1 : -1);
            return true;
        }
        if (k == InputConstants.KEY_HOME || k == InputConstants.KEY_END) {
            moveCursor(k == InputConstants.KEY_HOME ? -rows.size() : rows.size());
            return true;
        }
        if (k == InputConstants.KEY_PAGEDOWN || k == InputConstants.KEY_PAGEUP) {
            moveCursor((k == InputConstants.KEY_PAGEDOWN ? 1 : -1) * perPage());
            return true;
        }
        if ((k == InputConstants.KEY_RETURN || k == InputConstants.KEY_NUMPADENTER) && cursor >= 0) {
            activate(rows.get(cursor));
            return true;
        }
        return super.keyPressed(event);
    }

    private void moveCursor(int delta) {
        cursor = Math.max(0, Math.min(rows.size() - 1, (cursor < 0 && delta > 0 ? -1 : cursor) + delta));
        if (paged) pager.reveal(cursor);
        else scroller.ensureVisible(cursor * rowH, rowH);
    }

    /** What a screen reader says for a row. Subclasses describe their own content. */
    protected Component describe(R row) {
        return Component.empty();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        out.add(NarratedElementType.TITLE, Component.translatable("lumenui.narrator.list", rows.size()));
        if (cursor >= 0 && cursor < rows.size()) {
            out.add(NarratedElementType.POSITION, Narration.position(cursor, rows.size()));
            Component text = describe(rows.get(cursor));
            if (!text.getString().isEmpty()) out.add(NarratedElementType.HINT, text);
        }
    }
}
