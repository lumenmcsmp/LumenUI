package dev.lumenmc.ui.demo;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.logic.ScaleHelper;
import dev.lumenmc.ui.screen.LumenScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Accessibility checklist: live checks about this window and setup, plus the manual checks to try on any screen. */
final class A11yScreen extends LumenScreen {
    private record Check(boolean ok, String text) {
    }

    A11yScreen(@Nullable Screen parent) {
        super(Component.literal("Accessibility checklist"), parent);
    }

    @Override
    protected void init() {
        addDoneButton();
    }

    private List<Check> checks() {
        Minecraft mc = Minecraft.getInstance();
        var win = mc.getWindow();
        List<Check> out = new ArrayList<>();
        out.add(new Check(ScaleHelper.fits(win.getWidth(), win.getHeight(), (int) win.getGuiScale(), 427, 240),
                "GUI scale " + (int) win.getGuiScale() + " leaves at least 427x240 to lay out (max "
                        + ScaleHelper.maxScaleFor(win.getWidth(), win.getHeight(), 427, 240) + ")"));
        out.add(new Check(true, "Toasts carry a symbol, not only a color"));
        out.add(new Check(true, "Lists, tables, trees and slot grids narrate the focused row/cell"));
        out.add(new Check(true, "Lists and slot grids move with arrow keys; Enter or Space activates"));
        return out;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        Rect area = contentArea();
        int y = area.y();
        for (Check c : checks()) {
            int color = c.ok() ? palette().positive() : palette().warning();
            g.text(font, (c.ok() ? "[ok] " : "[!!] ") + c.text(), area.x(), y, color);
            y += font.lineHeight + 4;
        }
        y += 6;
        g.text(font, "Try by hand: Tab through any screen, turn the narrator on (Ctrl+B), switch themes.",
                area.x(), y, palette().textMuted());
    }
}
