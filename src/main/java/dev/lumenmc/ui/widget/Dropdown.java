package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.dialog.Underlay;
import dev.lumenmc.ui.logic.DropdownModel;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/**
 * A dropdown list drawn over its parent screen (the parent renders underneath, untouched). Pick with a click, or with
 * Up/Down + Enter; click elsewhere or press ESC to close. Open it from a button made with {@link #button}.
 */
public final class Dropdown<T> extends Screen {
    public record Option<T>(Component label, T value) {
    }

    private static final int ROW = 16;

    private final Screen parent;
    private int x;
    private final int anchorY;
    private final int anchorH;
    private int boxWidth;
    private final List<Option<T>> options;
    private final T selected;
    private final Consumer<T> onSelect;
    private DropdownModel model;
    private int top;

    /** {@code (x, y, width, height)} describe the button that opened it; the list opens below, or above if cramped. */
    public Dropdown(Screen parent, int x, int y, int width, int height, List<Option<T>> options, T selected,
                    Consumer<T> onSelect) {
        super(Component.empty());
        this.parent = parent;
        this.x = x;
        this.anchorY = y;
        this.anchorH = height;
        this.boxWidth = width;
        this.options = options;
        this.selected = selected;
        this.onSelect = onSelect;
    }

    /** A button showing "prefix value ▾" that opens a dropdown with the options. */
    public static <T> Button button(Screen owner, int x, int y, int w, int h, Component prefix, List<Option<T>> options,
                                    T selected, Consumer<T> onSelect) {
        Component current = options.stream().filter(o -> o.value().equals(selected)).map(Option::label).findFirst()
                .orElse(Component.empty());
        Component text = Component.empty().append(prefix).append(current).append(" ▾");
        // Read the position when pressed: scrolling lists move the button after it is created.
        Button[] self = new Button[1];
        self[0] = Button.builder(text, b -> Minecraft.getInstance().setScreenAndShow(
                new Dropdown<>(owner, self[0].getX(), self[0].getY(), self[0].getWidth(), self[0].getHeight(), options,
                        selected, onSelect))).bounds(x, y, w, h).build();
        return self[0];
    }

    @Override
    protected void init() {
        Underlay.prepare(parent, width, height);
        for (Option<T> o : options) boxWidth = Math.max(boxWidth, font.width(o.label()) + 20);
        int at = 0;
        for (int i = 0; i < options.size(); i++) if (options.get(i).value().equals(selected)) at = i;
        model = new DropdownModel(options.size(), DropdownModel.maxRowsFor(height, ROW), at);
        x = DropdownModel.popupLeft(width, x, boxWidth);
        top = DropdownModel.popupTop(height, anchorY, anchorH, model.visibleRows() * ROW);
    }

    private int indexAt(double mx, double my) {
        if (mx < x || mx >= x + boxWidth || my < top || my >= top + model.visibleRows() * ROW) return -1;
        return model.indexAtRow((int) ((my - top) / ROW));
    }

    private void choose(int index) {
        // Apply first: showing the parent rebuilds its widgets from the state the callback changes.
        if (index >= 0 && index < options.size()) onSelect.accept(options.get(index).value());
        if (minecraft.gui.screen() == this) minecraft.setScreenAndShow(parent);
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
        int h = model.visibleRows() * ROW;
        g.fill(x - 1, top - 1, x + boxWidth + 1, top + h + 1, p.popupBorder());
        g.fill(x, top, x + boxWidth, top + h, p.popupFill());
        int hover = indexAt(mouseX, mouseY);
        for (int row = 0; row < model.visibleRows(); row++) {
            int i = model.scroll() + row;
            if (i >= options.size()) break;
            int y = top + row * ROW;
            boolean current = options.get(i).value().equals(selected);
            if (i == hover || (hover < 0 && i == model.cursor())) g.fill(x, y, x + boxWidth, y + ROW, p.rowSelected());
            else if (current) g.fill(x, y, x + boxWidth, y + ROW, p.panel());
            g.text(font, options.get(i).label(), x + 4, y + 4, p.text());
            if (current) {
                g.text(font, "✔", x + boxWidth - 12 - (model.needsScrollbar() ? 4 : 0), y + 4, p.positive());
            }
        }
        if (model.needsScrollbar()) {
            int barH = Math.max(8, h * model.visibleRows() / model.size());
            int range = model.size() - model.visibleRows();
            int barY = top + (int) ((h - barH) * (model.scroll() / (double) range));
            g.fill(x + boxWidth - 3, barY, x + boxWidth - 1, barY + barH, p.textDim());
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            choose(indexAt(event.x(), event.y())); // outside the list: just closes
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        model.scrollBy(-(int) Math.signum(sy));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int k = event.key();
        if (k == InputConstants.KEY_DOWN || k == InputConstants.KEY_UP) {
            model.move(k == InputConstants.KEY_DOWN ? 1 : -1);
            return true;
        }
        if (k == InputConstants.KEY_RETURN || k == InputConstants.KEY_NUMPADENTER) {
            choose(model.cursor());
            return true;
        }
        return super.keyPressed(event);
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
