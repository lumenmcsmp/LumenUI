package dev.lumenmc.ui.overlay;

import org.jetbrains.annotations.ApiStatus;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Side;
import dev.lumenmc.ui.logic.ButtonPlacement;
import dev.lumenmc.ui.logic.ButtonPrefs;
import dev.lumenmc.ui.logic.OverlayGeometry;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A themed panel attached to the side of a container screen (inventory, chest, furnace...). It never covers the
 * window (it flips to the other side if needed), follows the window when the recipe book moves it, and stays on
 * screen at any GUI scale. The panel owns its widgets and swallows clicks inside it, so they never reach the container
 * (a click outside the window would otherwise drop the carried item).
 *
 * <pre>{@code
 * ContainerOverlay.builder(Component.literal("Locks"))
 *     .side(Side.LEFT).size(120, 80)
 *     .appliesTo(s -> s instanceof InventoryScreen)
 *     .content((inner, add) -> add.accept(new SlotGrid(inner.x(), inner.y(), 12, 1, model, painter, save)))
 *     .register();
 * }</pre>
 */
@ApiStatus.Experimental
public final class ContainerOverlay {
    private static final int PAD = 6;

    /** Adds widgets, positioned in screen coordinates inside {@code inner}. Called once per opened screen. */
    @FunctionalInterface
    public interface Content {
        void build(Rect inner, Consumer<AbstractWidget> add);
    }

    public static Builder builder(Component title) {
        return new Builder(title);
    }

    public static final class Builder {
        private final Component title;
        private Side side = Side.RIGHT;
        private int contentW = 100;
        private int contentH = 60;
        private int gap = 4;
        private int along = 0;
        private String id;
        private Predicate<AbstractContainerScreen<?>> filter = s -> true;
        private Content content = (inner, add) -> { };

        private Builder(Component title) {
            this.title = title;
        }

        public Builder side(Side side) {
            this.side = side;
            return this;
        }

        /** Size of the content area; the panel adds padding and the title bar around it. */
        public Builder size(int contentW, int contentH) {
            this.contentW = contentW;
            this.contentH = contentH;
            return this;
        }

        public Builder gap(int gap) {
            this.gap = gap;
            return this;
        }

        /** Shifts the panel along the window edge it is attached to. */
        public Builder alongEdge(int along) {
            this.along = along;
            return this;
        }

        /**
         * Stable id ({@code modid:name}). With an id the player can hide the panel and drag it by its title
         * (right mouse button), and it is listed in Mod Menu, LumenUI, "Screen buttons".
         */
        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder appliesTo(Predicate<AbstractContainerScreen<?>> filter) {
            this.filter = filter;
            return this;
        }

        public Builder content(Content content) {
            this.content = content;
            return this;
        }

        /** Hooks the overlay into every container screen that passes the filter. Call once, on client init. */
        public void register() {
            Builder cfg = this;
            ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
                if (!(screen instanceof AbstractContainerScreen<?> cs) || !cfg.filter.test(cs)) return;
                if (cfg.id != null) {
                    ScreenButtons.known(cfg.id, cfg.title);
                    if (!ButtonStore.prefs().isEnabled(cfg.id)) return;
                }
                new Instance(cfg, cs).attach();
            });
        }
    }

    /** One overlay on one opened screen. */
    private static final class Instance {
        private final Builder cfg;
        private final AbstractContainerScreen<?> screen;
        private final List<AbstractWidget> widgets = new ArrayList<>();
        private Rect panel = new Rect(0, 0, 0, 0);
        private AbstractWidget dragging;
        private AbstractWidget focused;
        private boolean movingPanel;
        private int grabX;
        private int grabY;

        Instance(Builder cfg, AbstractContainerScreen<?> screen) {
            this.cfg = cfg;
            this.screen = screen;
        }

        private int titleHeight() {
            return cfg.title.getString().isEmpty() ? 0 : Minecraft.getInstance().font.lineHeight + 4;
        }

        private Rect inner() {
            return new Rect(panel.x() + PAD, panel.y() + PAD + titleHeight(), cfg.contentW, cfg.contentH);
        }

        /** Places the panel for the window's current position, moving the widgets by the same delta. */
        private void layout() {
            int w = cfg.contentW + PAD * 2;
            int h = cfg.contentH + PAD * 2 + titleHeight();
            Rect placed = OverlayGeometry.place(ContainerScreenAccess.window(screen), screen.width, screen.height,
                    cfg.side, w, h, cfg.gap, cfg.along).rect();
            Rect next = placed;
            if (cfg.id != null) {
                ButtonPrefs prefs = ButtonStore.prefs();
                int[] p = ButtonPlacement.place(placed.x(), placed.y(), prefs.dx(cfg.id), prefs.dy(cfg.id), w, h, screen.width, screen.height);
                next = new Rect(p[0], p[1], w, h);
            }
            int dx = next.x() - panel.x();
            int dy = next.y() - panel.y();
            panel = next;
            if (dx != 0 || dy != 0) {
                for (AbstractWidget wd : widgets) {
                    wd.setX(wd.getX() + dx);
                    wd.setY(wd.getY() + dy);
                }
            }
        }

        void attach() {
            // Place first, then build: the widgets are created directly in their final position.
            layout();
            cfg.content.build(inner(), widgets::add);
            Decorated.setTyping(screen, cfg, false); // a re-init starts without focus

            ScreenEvents.beforeExtract(screen).register((s, g, mx, my, d) -> layout());
            ScreenEvents.afterExtract(screen).register((s, g, mx, my, d) -> draw(g, mx, my, d));
            ScreenMouseEvents.allowMouseClick(screen).register((s, e) -> click(e));
            ScreenMouseEvents.allowMouseDrag(screen).register((s, e, dx, dy) -> drag(e, dx, dy));
            ScreenMouseEvents.allowMouseRelease(screen).register((s, e) -> release(e));
            ScreenMouseEvents.allowMouseScroll(screen).register((s, x, y, sx, sy) -> scroll(x, y, sx, sy));
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, e) -> key(e));
            ScreenKeyboardEvents.allowCharType(screen).register((s, e) -> focused == null || !(focused instanceof EditBox) || !focused.charTyped(e));
        }

        private void draw(GuiGraphicsExtractor g, int mx, int my, float delta) {
            Palette p = ThemeRegistry.current().palette();
            g.fill(panel.x(), panel.y(), panel.right(), panel.bottom(), p.popupFill());
            g.outline(panel.x(), panel.y(), panel.w(), panel.h(), p.popupBorder());
            if (titleHeight() > 0) {
                g.text(Minecraft.getInstance().font, cfg.title, panel.x() + PAD, panel.y() + PAD, p.title());
            }
            for (AbstractWidget wd : widgets) wd.extractRenderState(g, mx, my, delta);
        }

        /** Returns false (swallow) for anything inside the panel. */
        private boolean click(MouseButtonEvent e) {
            if (cfg.id != null && e.button() == InputConstants.MOUSE_BUTTON_RIGHT && panel.contains(e.x(), e.y())
                    && e.y() < panel.y() + PAD + Math.max(titleHeight(), PAD)) {
                movingPanel = true;
                grabX = (int) e.x() - panel.x();
                grabY = (int) e.y() - panel.y();
                return false;
            }
            if (!panel.contains(e.x(), e.y())) {
                setFocus(null);
                return true;
            }
            for (int i = widgets.size() - 1; i >= 0; i--) {
                AbstractWidget wd = widgets.get(i);
                if (wd.visible && wd.active && wd.mouseClicked(e, false)) {
                    dragging = wd;
                    setFocus(wd);
                    return false;
                }
            }
            setFocus(null);
            return false;
        }

        private boolean drag(MouseButtonEvent e, double dx, double dy) {
            if (movingPanel) {
                Rect win = ContainerScreenAccess.window(screen);
                int w = cfg.contentW + PAD * 2;
                int h = cfg.contentH + PAD * 2 + titleHeight();
                Rect placed = OverlayGeometry.place(win, screen.width, screen.height, cfg.side, w, h, cfg.gap, cfg.along).rect();
                int[] off = ButtonPlacement.offsetFor((int) e.x() - grabX, (int) e.y() - grabY, placed.x(), placed.y(), w, h,
                        screen.width, screen.height);
                ButtonStore.prefs().setOffset(cfg.id, off[0], off[1]);
                return false;
            }
            if (dragging == null) return true;
            dragging.mouseDragged(e, dx, dy);
            return false;
        }

        private boolean release(MouseButtonEvent e) {
            if (movingPanel) {
                movingPanel = false;
                ButtonStore.save();
                return false;
            }
            if (dragging == null) return true;
            dragging.mouseReleased(e);
            dragging = null;
            return false;
        }

        private boolean scroll(double x, double y, double sx, double sy) {
            if (!panel.contains(x, y)) return true;
            for (AbstractWidget wd : widgets) {
                if (wd.isMouseOver(x, y) && wd.mouseScrolled(x, y, sx, sy)) break;
            }
            return false;
        }

        /** A focused text box gets every key (typing 'e' must not close the inventory); other widgets only what they use. */
        private boolean key(net.minecraft.client.input.KeyEvent e) {
            if (focused == null) return true;
            boolean text = focused instanceof EditBox;
            if (text && e.key() == InputConstants.KEY_ESCAPE) {
                setFocus(null);
                return false;
            }
            boolean handled = focused.keyPressed(e);
            return !(handled || text);
        }

        private void setFocus(AbstractWidget wd) {
            if (focused == wd) return;
            if (focused != null) focused.setFocused(false);
            focused = wd;
            if (wd != null) wd.setFocused(true);
            Decorated.setTyping(screen, cfg, wd instanceof EditBox);
        }
    }

    private ContainerOverlay() {
    }
}
