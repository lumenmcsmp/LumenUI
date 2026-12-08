package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Row;
import dev.lumenmc.ui.logic.TabModel;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.IntConsumer;

/** Horizontal tab strip. Click a tab, or use Left/Right while it has focus. Tab widths follow their labels. */
public final class TabBar extends AbstractWidget {
    private static final int PAD = 16;
    private static final int GAP = 2;

    private final List<Component> labels;
    private final TabModel model;
    private final IntConsumer onChange;

    public TabBar(int x, int y, int w, int h, List<Component> labels, int selected, IntConsumer onChange) {
        super(x, y, w, h, Component.empty());
        this.labels = labels;
        this.model = new TabModel(labels.size(), selected);
        this.onChange = onChange;
    }

    public int selected() {
        return model.selected();
    }

    private List<Rect> tabRects() {
        Font font = Minecraft.getInstance().font;
        int[] weights = labels.stream().mapToInt(l -> font.width(l) + PAD).toArray();
        return Row.weighted(new Rect(getX(), getY(), getWidth(), getHeight()), GAP, weights);
    }

    private int tabAt(double mx, double my) {
        List<Rect> rects = tabRects();
        for (int i = 0; i < rects.size(); i++) {
            if (rects.get(i).contains(mx, my)) return i;
        }
        return -1;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Font font = Minecraft.getInstance().font;
        Palette p = ThemeRegistry.current().palette();
        List<Rect> rects = tabRects();
        for (int i = 0; i < rects.size(); i++) {
            Rect r = rects.get(i);
            boolean sel = i == model.selected();
            boolean hover = r.contains(mouseX, mouseY);
            g.fill(r.x(), r.y(), r.right(), r.bottom(), sel ? p.rowSelected() : hover ? p.panelAlt() : p.panel());
            if (sel) g.fill(r.x(), r.bottom() - 2, r.right(), r.bottom(), p.accent());
            int tx = r.x() + (r.w() - font.width(labels.get(i))) / 2;
            int ty = r.y() + (r.h() - font.lineHeight) / 2;
            g.text(font, labels.get(i), tx, ty, sel ? p.text() : p.textMuted());
        }
        if (isFocused()) g.outline(getX(), getY(), getWidth(), getHeight(), p.accent());
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        int i = tabAt(event.x(), event.y());
        if (i >= 0 && model.select(i)) onChange.accept(i);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int k = event.key();
        int delta = k == InputConstants.KEY_RIGHT ? 1 : k == InputConstants.KEY_LEFT ? -1 : 0;
        if (delta == 0) return super.keyPressed(event);
        if (model.step(delta)) onChange.accept(model.selected());
        return true;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        out.add(NarratedElementType.TITLE, Component.translatable("lumenui.narrator.tab", model.selected() + 1, labels.size())
                .append(": ").append(labels.get(model.selected())));
    }
}
