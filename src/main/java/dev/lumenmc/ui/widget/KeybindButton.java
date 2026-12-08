package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Button that rebinds a key. Click it, then press a key or click a mouse button; ESC unbinds. Works with any stored
 * key (config files), not only vanilla {@code KeyMapping}s.
 */
public final class KeybindButton extends AbstractButton implements KeyCapturing {
    private final Component label;
    private final Supplier<InputConstants.Key> get;
    private final Consumer<InputConstants.Key> set;
    private final @Nullable Predicate<InputConstants.Key> conflicts;
    private boolean listening;

    public KeybindButton(int x, int y, int w, Component label, Supplier<InputConstants.Key> get,
                         Consumer<InputConstants.Key> set, @Nullable Predicate<InputConstants.Key> conflicts) {
        super(x, y, w, 20, Component.empty());
        this.label = label;
        this.get = get;
        this.set = set;
        this.conflicts = conflicts;
        refresh();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        extractDefaultSprite(g);
        extractDefaultLabel(g.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    @Override
    public boolean capturesKeys() {
        return listening;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        listening = true;
        refresh();
    }

    private void bind(InputConstants.Key key) {
        listening = false;
        set.accept(key);
        refresh();
    }

    private void refresh() {
        InputConstants.Key key = get.get();
        boolean unbound = key.equals(InputConstants.UNKNOWN);
        var p = ThemeRegistry.current().palette();
        MutableComponent value;
        if (listening) {
            value = Component.literal("> ").append(Component.literal("???").withColor(p.warning())).append(" <");
        } else if (unbound) {
            value = Component.translatable("key.keyboard.unknown").withColor(p.textDim());
        } else if (conflicts != null && conflicts.test(key)) {
            value = key.getDisplayName().copy().withColor(p.negative());
        } else {
            value = key.getDisplayName().copy();
        }
        setMessage(Component.empty().append(label).append(": ").append(value));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!listening) return super.keyPressed(event);
        if (event.key() == InputConstants.KEY_ESCAPE) bind(InputConstants.UNKNOWN);
        else bind(InputConstants.Type.KEYBOARD.getOrCreate(event.key()));
        return true;
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo info) {
        return listening || super.isValidClickButton(info);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (listening) {
            bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            return;
        }
        super.onClick(event, doubleClick);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused && listening) {
            listening = false;
            refresh();
        }
    }
}
