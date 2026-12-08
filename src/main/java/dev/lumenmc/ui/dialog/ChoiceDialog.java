package dev.lumenmc.ui.dialog;

import dev.lumenmc.ui.layout.Column;
import dev.lumenmc.ui.layout.Rect;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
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
        return textH + (choices.size() + 1) * (theme().buttonHeight() + 4);
    }

    @Override
    protected void build(Rect content) {
        int bh = theme().buttonHeight();
        int textH = lines.isEmpty() ? 0 : lines.size() * font.lineHeight + 8;
        Column col = new Column(new Rect(content.x(), content.y() + textH, content.w(), content.h() - textH), 4);
        for (Choice<T> c : choices) {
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

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractRenderState(g, mouseX, mouseY, partial);
        int y = panel().y() + PAD + font.lineHeight + 8;
        for (FormattedCharSequence line : lines) {
            g.text(font, line, panel().x() + (panel().w() - WIDTH) / 2, y, palette().text());
            y += font.lineHeight;
        }
    }
}
