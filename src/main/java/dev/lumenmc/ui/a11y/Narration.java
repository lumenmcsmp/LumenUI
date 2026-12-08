package dev.lumenmc.ui.a11y;

import org.jetbrains.annotations.ApiStatus;
import net.minecraft.network.chat.Component;

/** Builds the sentence a screen reader says for a control: "Label, type, state". Keeps wording consistent across widgets. */
@ApiStatus.Experimental
public final class Narration {
    private Narration() {
    }

    public static Component control(Component label, String type, String state) {
        Component out = Component.empty().copy().append(label).append(", ").append(type);
        if (state != null && !state.isEmpty()) out = out.copy().append(", ").append(state);
        return out;
    }

    public static Component toggle(Component label, boolean on) {
        return control(label, Component.translatable("lumenui.narrator.toggle").getString(),
                Component.translatable(on ? "options.on" : "options.off").getString());
    }

    public static Component slider(Component label, String valueText) {
        return control(label, Component.translatable("lumenui.narrator.slider").getString(), valueText);
    }

    public static Component position(int index, int count) {
        return Component.translatable("lumenui.narrator.position", index + 1, count);
    }
}
