package dev.lumenmc.ui.screen;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.UiLayout;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.Theme;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import dev.lumenmc.ui.widget.KeyCapturing;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Base class for every LumenUI screen: themed title, standard margins, a back-stack through {@code parent}, and ESC
 * returning to the previous screen. Subclasses build widgets in {@link #init()} using {@link #layout()}.
 */
public abstract class LumenScreen extends Screen {
    protected static final int TITLE_Y = 12;

    protected final @Nullable Screen parent;

    protected LumenScreen(Component title, @Nullable Screen parent) {
        super(title);
        this.parent = parent;
    }

    protected Theme theme() {
        return ThemeRegistry.current();
    }

    protected Palette palette() {
        return theme().palette();
    }

    /** Layout for the current window size and theme. Cheap: call it from {@code init()} each time. */
    protected UiLayout layout() {
        return new UiLayout(this.width, this.height, theme());
    }

    /** Full content column from just under the title down to the footer button. */
    protected Rect contentArea() {
        UiLayout l = layout();
        return l.content(TITLE_Y + this.font.lineHeight + 10, theme().buttonHeight() + 8);
    }

    /** Opens another screen on top of this one (this screen becomes its {@code parent}). */
    protected void open(Screen next) {
        this.minecraft.setScreenAndShow(next);
    }

    /** Adds a centered "Done" button pinned to the bottom that closes the screen. */
    protected Button addDoneButton() {
        UiLayout l = layout();
        return this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(l.left(), l.footerY(), l.width(), theme().buttonHeight()).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        if (drawsTitle()) graphics.centeredText(this.font, this.title, this.width / 2, TITLE_Y, palette().title());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // Widgets that are capturing keys (keybind buttons) get them before ESC can close the screen.
        if (getFocused() instanceof KeyCapturing c && c.capturesKeys()) {
            return getFocused().keyPressed(event);
        }
        return super.keyPressed(event);
    }

    /** Whether the base class draws the title at the top. Override with false for screens that lay out their own header. */
    protected boolean drawsTitle() {
        return true;
    }

    /** Called before leaving to the parent. Override to save state. */
    protected void onLeave() {
    }

    @Override
    public void onClose() {
        onLeave();
        this.minecraft.setScreenAndShow(this.parent);
    }
}
