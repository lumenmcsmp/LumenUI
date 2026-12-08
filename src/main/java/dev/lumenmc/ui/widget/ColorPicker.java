package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.dialog.Underlay;
import dev.lumenmc.ui.logic.Hsv;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.OptionalInt;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * Modal HSV colour picker drawn over its parent: a saturation/value square, a hue bar and a hex field. OK applies the
 * RGB value (0xRRGGBB, no alpha); Cancel/ESC discards it.
 */
public final class ColorPicker extends Screen {
    private static final int CELLS = 24;
    private static final int CELL = 4;
    private static final int SQUARE = CELLS * CELL;
    private static final int HUE_W = 14;
    private static final int GAP = 8;
    private static final int PAD = 10;
    private static final int[] HUE_STOPS = {0xFF0000, 0xFFFF00, 0x00FF00, 0x00FFFF, 0x0000FF, 0xFF00FF, 0xFF0000};

    private enum Drag { NONE, SQUARE, HUE }

    private final Screen parent;
    private final IntConsumer onPick;
    private double h;
    private double s;
    private double v;
    private Drag drag = Drag.NONE;
    private EditBox hex;
    private boolean syncing;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;

    public ColorPicker(Screen parent, int initialRgb, IntConsumer onPick) {
        super(Component.translatable("lumenui.color.title"));
        this.parent = parent;
        this.onPick = onPick;
        double[] hsv = Hsv.fromRgb(initialRgb);
        this.h = hsv[0];
        this.s = hsv[1];
        this.v = hsv[2];
    }

    /** A button showing "label ■" with the current colour; click to open the picker. */
    public static Button button(Screen owner, int x, int y, int w, int h, Component label, IntSupplier get,
                                IntConsumer set) {
        return Button.builder(swatchText(label, get.getAsInt()), b -> Minecraft.getInstance()
                .setScreenAndShow(new ColorPicker(owner, get.getAsInt(), set))).bounds(x, y, w, h).build();
    }

    private static Component swatchText(Component label, int rgb) {
        return Component.empty().append(label).append(" ").append(Component.literal("■").withColor(0xFF000000 | rgb));
    }

    private int rgb() {
        return Hsv.toRgb(h, s, v);
    }

    private int squareX() {
        return panelX + PAD;
    }

    private int squareY() {
        return panelY + PAD + font.lineHeight + 6;
    }

    private int hueX() {
        return squareX() + SQUARE + GAP;
    }

    @Override
    protected void init() {
        Underlay.prepare(parent, width, height);
        panelW = PAD * 2 + SQUARE + GAP + HUE_W;
        panelH = PAD + font.lineHeight + 6 + SQUARE + 8 + 20 + 6 + 20 + PAD;
        panelX = (width - panelW) / 2;
        panelY = Math.max(4, (height - panelH) / 2);
        int rowY = squareY() + SQUARE + 8;
        hex = new EditBox(font, squareX() + 24, rowY, SQUARE + GAP + HUE_W - 24, 20, Component.translatable("lumenui.narrator.hex"));
        hex.setMaxLength(7);
        hex.setValue(Hsv.formatHex(rgb()));
        hex.setResponder(text -> {
            if (syncing) return;
            OptionalInt parsed = Hsv.parseHex(text);
            if (parsed.isPresent()) {
                double[] hsv = Hsv.fromRgb(parsed.getAsInt());
                // Keep the hue when the colour is grey: hue is meaningless there and would jump to 0.
                if (hsv[1] > 0 && hsv[2] > 0) h = hsv[0];
                s = hsv[1];
                v = hsv[2];
            }
        });
        addRenderableWidget(hex);
        int by = rowY + 26;
        int half = (SQUARE + GAP + HUE_W - 4) / 2;
        addRenderableWidget(Button.builder(Component.translatable("gui.ok"), b -> {
            onPick.accept(rgb());
            if (minecraft.gui.screen() == this) minecraft.setScreenAndShow(parent);
        }).bounds(squareX(), by, half, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
                .bounds(squareX() + half + 4, by, half, 20).build());
    }

    private void syncHex() {
        syncing = true;
        hex.setValue(Hsv.formatHex(rgb()));
        syncing = false;
    }

    private void applyMouse(double mx, double my) {
        if (drag == Drag.SQUARE) {
            s = clamp01((mx - squareX()) / (SQUARE - 1));
            v = 1 - clamp01((my - squareY()) / (SQUARE - 1));
        } else if (drag == Drag.HUE) {
            h = Math.min(0.99999, clamp01((my - squareY()) / (SQUARE - 1)));
        }
        syncHex();
    }

    private static double clamp01(double d) {
        return Math.max(0, Math.min(1, d));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        // the parent draws its own background
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        Palette p = ThemeRegistry.current().palette();
        Underlay.draw(parent, g, partial);
        g.fill(0, 0, width, height, p.backdrop());
        g.fill(panelX - 1, panelY - 1, panelX + panelW + 1, panelY + panelH + 1, p.popupBorder());
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, p.popupFill());
        g.text(font, title, panelX + PAD, panelY + PAD, p.title());

        int sx = squareX();
        int sy = squareY();
        for (int j = 0; j < CELLS; j++) {
            for (int i = 0; i < CELLS; i++) {
                int c = 0xFF000000 | Hsv.toRgb(h, i / (double) (CELLS - 1), 1 - j / (double) (CELLS - 1));
                g.fill(sx + i * CELL, sy + j * CELL, sx + (i + 1) * CELL, sy + (j + 1) * CELL, c);
            }
        }
        int hx = hueX();
        int seg = SQUARE / (HUE_STOPS.length - 1);
        for (int i = 0; i < HUE_STOPS.length - 1; i++) {
            g.fillGradient(hx, sy + i * seg, hx + HUE_W, sy + (i + 1) * seg, 0xFF000000 | HUE_STOPS[i],
                    0xFF000000 | HUE_STOPS[i + 1]);
        }
        // Markers
        int mx = sx + (int) Math.round(s * (SQUARE - 1));
        int my = sy + (int) Math.round((1 - v) * (SQUARE - 1));
        g.outline(mx - 3, my - 3, 7, 7, 0xFFFFFFFF);
        g.outline(mx - 2, my - 2, 5, 5, 0xFF000000);
        int hy = sy + (int) Math.round(h * (SQUARE - 1));
        g.outline(hx - 1, hy - 2, HUE_W + 2, 5, 0xFFFFFFFF);
        // Preview
        int rowY = sy + SQUARE + 8;
        g.fill(sx, rowY, sx + 20, rowY + 20, p.popupBorder());
        g.fill(sx + 1, rowY + 1, sx + 19, rowY + 19, 0xFF000000 | rgb());
        super.extractRenderState(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            double mx = event.x();
            double my = event.y();
            if (mx >= squareX() && mx < squareX() + SQUARE && my >= squareY() && my < squareY() + SQUARE) {
                drag = Drag.SQUARE;
                applyMouse(mx, my);
                return true;
            }
            if (mx >= hueX() && mx < hueX() + HUE_W && my >= squareY() && my < squareY() + SQUARE) {
                drag = Drag.HUE;
                applyMouse(mx, my);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (drag != Drag.NONE) {
            applyMouse(event.x(), event.y());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        drag = Drag.NONE;
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
