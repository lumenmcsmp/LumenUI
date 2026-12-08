package dev.lumenmc.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Search field with a hint; right-click clears it. */
public final class SearchBox extends EditBox {
    private static final int RIGHT_BUTTON = InputConstants.MOUSE_BUTTON_RIGHT;

    public SearchBox(Font font, int x, int y, int w, int h, Component hint, String initial, Consumer<String> onChange) {
        super(font, x, y, w, h, hint);
        setHint(hint);
        setMaxLength(64);
        setValue(initial);
        setResponder(onChange);
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo info) {
        return info.button() == InputConstants.MOUSE_BUTTON_LEFT || info.button() == RIGHT_BUTTON;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == RIGHT_BUTTON) {
            setValue("");
            return;
        }
        super.onClick(event, doubleClick);
    }
}
