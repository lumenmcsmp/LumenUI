package dev.lumenmc.ui.dialog;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.layout.Row;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** "Type a value" dialog. OK stays disabled while the text is blank or rejected by {@code valid}; Enter confirms. */
public final class TextPrompt extends Modal {
    private static final int WIDTH = 200;

    private final String initial;
    /** What is in the box; kept so a window resize does not throw away the typing. */
    private String value;
    private final int maxLength;
    private final Predicate<String> valid;
    private final Consumer<String> onDone;
    private EditBox box;
    private Button ok;

    public TextPrompt(Screen parent, Component title, String initial, int maxLength, Predicate<String> valid,
                      Consumer<String> onDone) {
        super(title, parent);
        this.initial = initial;
        this.value = initial;
        this.maxLength = maxLength;
        this.valid = valid;
        this.onDone = onDone;
    }

    public static void open(Screen parent, String title, String initial, Consumer<String> onDone) {
        Minecraft.getInstance().setScreenAndShow(
                new TextPrompt(parent, Component.literal(title), initial, 32, s -> true, onDone));
    }

    @Override
    protected int contentWidth() {
        return WIDTH;
    }

    @Override
    protected int contentHeight() {
        return theme().buttonHeight() * 2 + 8;
    }

    private boolean accepts(String text) {
        String t = text.trim();
        return !t.isEmpty() && valid.test(t);
    }

    @Override
    protected void build(Rect content) {
        int bh = theme().buttonHeight();
        box = new EditBox(font, content.x(), content.y(), content.w(), bh, title);
        box.setMaxLength(maxLength);
        box.setValue(value);
        box.setResponder(s -> {
            value = s;
            if (ok != null) ok.active = accepts(s);
        });
        addRenderableWidget(box);
        setInitialFocus(box);
        int by = content.bottom() - bh;
        List<Rect> cells = Row.split(new Rect(content.x(), by, content.w(), bh), 2, theme().gap());
        ok = addRenderableWidget(Button.builder(Component.translatable("gui.ok"), b -> submit())
                .bounds(cells.get(0).x(), by, cells.get(0).w(), bh).build());
        ok.active = accepts(box.getValue());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> close())
                .bounds(cells.get(1).x(), by, cells.get(1).w(), bh).build());
    }

    private void submit() {
        String t = box.getValue().trim();
        if (!accepts(t)) return;
        onDone.accept(t);
        finish();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        boolean enter = event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER;
        // Enter on another button (Cancel) belongs to that button.
        if (enter && (getFocused() == null || getFocused() == box || getFocused() == ok)) {
            submit();
            return true;
        }
        return super.keyPressed(event);
    }
}
