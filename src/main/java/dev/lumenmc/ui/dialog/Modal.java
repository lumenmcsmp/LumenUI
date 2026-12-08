package dev.lumenmc.ui.dialog;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.Theme;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Base for small dialogs: the parent screen renders underneath, dimmed, with a bordered panel on top holding a title and
 * the subclass' content. ESC closes it. Subclasses give the content size and add their widgets in {@link #build}.
 */
public abstract class Modal extends Screen {
    protected static final int PAD = 10;

    protected final Screen parent;
    private Rect panel = new Rect(0, 0, 0, 0);

    protected Modal(Component title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    protected Theme theme() {
        return ThemeRegistry.current();
    }

    protected Palette palette() {
        return theme().palette();
    }

    /** Width of the content area (the panel adds padding around it). */
    protected abstract int contentWidth();

    /** Height of the content area, below the title. */
    protected abstract int contentHeight();

    /** Adds widgets inside {@code content}. Called from {@code init()} each time the window changes. */
    protected abstract void build(Rect content);

    @Override
    protected void init() {
        Underlay.prepare(parent, width, height);
        int w = Math.max(contentWidth(), font.width(title)) + PAD * 2;
        int h = PAD + font.lineHeight + 8 + contentHeight() + PAD;
        panel = new Rect((width - w) / 2, Math.max(4, (height - h) / 2), w, h);
        int cx = panel.x() + (w - contentWidth()) / 2;
        build(new Rect(cx, panel.y() + PAD + font.lineHeight + 8, contentWidth(), contentHeight()));
    }

    protected Rect panel() {
        return panel;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        // the parent draws its own background
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        Palette p = palette();
        Underlay.draw(parent, g, partial);
        g.fill(0, 0, width, height, p.backdrop());
        g.fill(panel.x() - 1, panel.y() - 1, panel.right() + 1, panel.bottom() + 1, p.popupBorder());
        g.fill(panel.x(), panel.y(), panel.right(), panel.bottom(), p.popupFill());
        g.centeredText(font, title, panel.centerX(), panel.y() + PAD, p.title());
        super.extractRenderState(g, mouseX, mouseY, partial);
    }

    /**
     * Back to the parent, unless a callback already opened another screen (a wizard, a follow-up dialog): that one
     * must stay on top.
     */
    protected void finish() {
        if (minecraft.gui.screen() == this) close();
    }

    /** Back to the parent screen. */
    protected void close() {
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public void onClose() {
        close();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
