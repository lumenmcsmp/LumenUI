package dev.lumenmc.ui.overlay;

import org.jetbrains.annotations.ApiStatus;
import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.logic.FocusRing;
import dev.lumenmc.ui.logic.SlotGridModel;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * A grid of square cells with a small state each (see {@link SlotGridModel}). Click a cell to advance its state, or
 * press and drag across several to paint them all with the same state. Generalizes StashRange's lock grid: the mod maps
 * cells to slots and decides what the states mean.
 */
@ApiStatus.Experimental
public final class SlotGrid extends AbstractWidget {
    /** Draws one cell. {@code state} is the model state; {@code hovered} is true under the cursor. */
    @FunctionalInterface
    public interface CellPainter {
        void paint(GuiGraphicsExtractor g, Rect cell, int index, int state, boolean hovered);
    }

    private final SlotGridModel model;
    private final int cell;
    private final int gap;
    private final CellPainter painter;
    private final Runnable onChange;
    private final FocusRing focus;

    public SlotGrid(int x, int y, int cell, int gap, SlotGridModel model, CellPainter painter, Runnable onChange) {
        super(x, y, model.bounds(0, 0, cell, gap).w(), model.bounds(0, 0, cell, gap).h(), Component.empty());
        this.model = model;
        this.cell = cell;
        this.gap = gap;
        this.painter = painter;
        this.onChange = onChange;
        this.focus = new FocusRing(model.size(), model.columns());
    }

    /** Off cells are plain; on cells (state 1) are filled with the accent; further states use the given colors. */
    public static CellPainter defaultPainter(int... stateColors) {
        return (g, r, index, state, hovered) -> {
            Palette p = ThemeRegistry.current().palette();
            g.fill(r.x(), r.y(), r.right(), r.bottom(), hovered ? p.rowHover() : p.panelAlt());
            if (state > 0) {
                int color = state - 1 < stateColors.length ? stateColors[state - 1] : p.accent();
                g.fill(r.x() + 1, r.y() + 1, r.right() - 1, r.bottom() - 1, color);
            }
            g.outline(r.x(), r.y(), r.w(), r.h(), p.popupBorder());
        };
    }

    public SlotGridModel model() {
        return model;
    }

    private Rect area() {
        return new Rect(getX(), getY(), getWidth(), getHeight());
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Rect area = area();
        int hover = model.cellAt(area, cell, gap, mouseX, mouseY);
        for (int i = 0; i < model.size(); i++) {
            painter.paint(g, model.cellRect(area, cell, gap, i), i, model.get(i), i == hover);
        }
        if (isFocused() && focus.index() >= 0) {
            Rect r = model.cellRect(area, cell, gap, focus.index());
            g.outline(r.x() - 1, r.y() - 1, r.w() + 2, r.h() + 2, ThemeRegistry.current().palette().accent());
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        int hit = model.cellAt(area(), cell, gap, event.x(), event.y());
        if (hit >= 0) focus.set(hit);
        if (model.beginPaint(hit)) onChange.run();
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (model.dragTo(model.cellAt(area(), cell, gap, event.x(), event.y()))) onChange.run();
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        model.endPaint();
    }

    /** Arrows move the cursor cell; Space or Enter advances its state. */
    @Override
    public boolean keyPressed(KeyEvent event) {
        int k = event.key();
        int dx = k == InputConstants.KEY_RIGHT ? 1 : k == InputConstants.KEY_LEFT ? -1 : 0;
        int dy = k == InputConstants.KEY_DOWN ? 1 : k == InputConstants.KEY_UP ? -1 : 0;
        if (dx != 0 || dy != 0) {
            focus.arrow(dx, dy);
            return true;
        }
        if (k == InputConstants.KEY_SPACE || k == InputConstants.KEY_RETURN || k == InputConstants.KEY_NUMPADENTER) {
            int i = focus.index();
            if (model.beginPaint(i)) onChange.run();
            model.endPaint();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        out.add(NarratedElementType.TITLE, Component.translatable("lumenui.narrator.grid", model.columns(), model.rows()));
        int i = focus.index();
        if (i >= 0) {
            out.add(NarratedElementType.POSITION, Component.translatable("lumenui.narrator.cell", i % model.columns() + 1, i / model.columns() + 1, String.valueOf(model.get(i))));
        }
    }
}
