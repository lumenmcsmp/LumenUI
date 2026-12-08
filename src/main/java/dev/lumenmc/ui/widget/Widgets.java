package dev.lumenmc.ui.widget;

import dev.lumenmc.ui.theme.ThemeRegistry;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Small factories for the common vanilla-button based widgets. */
public final class Widgets {
    private Widgets() {
    }

    /** A button that shows "Label: ON/OFF" (green/red) and flips the value when pressed. */
    public static Button toggle(int x, int y, int w, Component label, @Nullable Component tooltip,
                                BooleanSupplier get, Consumer<Boolean> set) {
        Button button = Button.builder(toggleText(label, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(toggleText(label, get.getAsBoolean()));
        }).bounds(x, y, w, 20).build();
        return withTooltip(button, tooltip);
    }

    public static Component toggleText(Component label, boolean on) {
        int color = on ? ThemeRegistry.current().palette().positive() : ThemeRegistry.current().palette().negative();
        MutableComponent state = Component.translatable(on ? "options.on" : "options.off").withColor(color);
        return Component.empty().append(label).append(": ").append(state);
    }

    /**
     * Cycles through {@code values} on click (shift-click goes backwards). Shows "Label: name".
     */
    public static <T> Button cycle(int x, int y, int w, Component label, @Nullable Component tooltip, List<T> values,
                                   Supplier<T> get, Consumer<T> set, Function<T, Component> name) {
        Button button = Button.builder(cycleText(label, name.apply(get.get())), b -> {
            if (values.isEmpty()) return;
            int i = Math.max(0, values.indexOf(get.get()));
            int step = net.minecraft.client.Minecraft.getInstance().hasShiftDown() ? -1 : 1;
            T next = values.get(Math.floorMod(i + step, values.size()));
            set.accept(next);
            b.setMessage(cycleText(label, name.apply(next)));
        }).bounds(x, y, w, 20).build();
        return withTooltip(button, tooltip);
    }

    private static Component cycleText(Component label, Component value) {
        return Component.empty().append(label).append(": ").append(value);
    }

    public static Button plain(int x, int y, int w, Component text, @Nullable Component tooltip, Button.OnPress action) {
        return withTooltip(Button.builder(text, action).bounds(x, y, w, 20).build(), tooltip);
    }

    public static Button withTooltip(Button button, @Nullable Component tooltip) {
        if (tooltip != null) button.setTooltip(Tooltip.create(tooltip));
        return button;
    }
}
