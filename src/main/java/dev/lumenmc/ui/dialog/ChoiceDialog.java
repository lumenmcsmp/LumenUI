package dev.lumenmc.ui.dialog;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Column;
import dev.lumenmc.ui.layout.Rect;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.function.Consumer;

/** A message with one button per choice plus Cancel. The picked value goes to {@code onPick}, then it closes. */
public final class ChoiceDialog<T> extends Modal {
    public record Choice<T>(Component label, T value) {
    }

    private static final int WIDTH = 200;

    private final Component message;
    private final List<Choice<T>> choices;
    private final Consumer<T> onPick;
    private List<FormattedCharSequence> lines = List.of();
    private int first;
    private int visible;

    public ChoiceDialog(Screen parent, Component title, Component message, List<Choice<T>> choices, Consumer<T> onPick) {
        super(title, parent);
        this.message = message;
        this.choices = choices;
        this.onPick = onPick;
    }

    @Override
    protected int contentWidth() {
        return WIDTH;
    }

    @Override
    protected int contentHeight() {
        lines = font.split(message, WIDTH);
        int textH = lines.isEmpty() ? 0 : lines.size() * font.lineHeight + 8;
        int chrome = PAD * 2 + font.lineHeight + 8 + 8; // padding, title, screen margin
        visible = visibleChoices(height - chrome - textH, theme().buttonHeight() + 4, choices.size());
        first = Math.max(0, Math.min(first, choices.size() - visible));
        return textH + (visible + 1) * (theme().buttonHeight() + 4);
    }

    @Override
    protected void build(Rect content) {
        int bh = theme().buttonHeight();
        int textH = lines.isEmpty() ? 0 : lines.size() * font.lineHeight + 8;
        Column col = new Column(new Rect(content.x(), content.y() + textH, content.w(), content.h() - textH), 4);
        for (Choice<T> c : choices.subList(first, first + visible)) {
            Rect r = col.next(bh);
            addRenderableWidget(Button.builder(c.label(), b -> {
                onPick.accept(c.value());
                finish();
            }).bounds(r.x(), r.y(), r.w(), bh).build());
        }
        Rect r = col.next(bh);
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> close())
                .bounds(r.x(), r.y(), r.w(), bh).build());
    }

    /** How many choice buttons fit in {@code room} pixels, keeping one row for Cancel. */
    static int visibleChoices(int room, int rowPitch, int choices) {
        return Math.min(choices, Math.max(1, room / rowPitch - 1));
    }

    private boolean scrollChoices(int delta) {
        int next = Math.max(0, Math.min(choices.size() - visible, first + delta));
        if (next == first) return false;
        first = next;
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        return scrollChoices(-(int) Math.signum(sy)) || super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_PAGEDOWN && scrollChoices(visible)) return true;
        if (event.key() == InputConstants.KEY_PAGEUP && scrollChoices(-visible)) return true;
        return super.keyPressed(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        int y = panel().y() + PAD + font.lineHeight + 8;
        for (FormattedCharSequence line : lines) {
            g.text(font, line, panel().x() + (panel().w() - WIDTH) / 2, y, palette().text());
            y += font.lineHeight;
        }
        // Arrows beside the list when there is more above or below.
        int ax = panel().right() - PAD + 2;
        int top = panel().y() + PAD + font.lineHeight + 8 + (lines.isEmpty() ? 0 : lines.size() * font.lineHeight + 8);
        if (first > 0) g.text(font, "▲", ax, top, palette().textMuted());
        if (first + visible < choices.size()) {
            g.text(font, "▼", ax, top + visible * (theme().buttonHeight() + 4) - 4 - font.lineHeight, palette().textMuted());
        }
    }
}
