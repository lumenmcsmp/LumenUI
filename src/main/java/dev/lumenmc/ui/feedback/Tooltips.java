package dev.lumenmc.ui.feedback;

import org.jetbrains.annotations.ApiStatus;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Rich multi-line tooltips: a title, colored lines, a leading symbol per line, and a muted hint. Vanilla wraps long
 * lines and keeps the tooltip on screen.
 * <pre>{@code
 * button.setTooltip(Tooltips.builder().title("Quick stack").line("Moves matching items").good("Range: 8").hint("Shift: all").build());
 * }</pre>
 */
@ApiStatus.Experimental
public final class Tooltips {
    private Tooltips() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final List<Component> lines = new ArrayList<>();

        public Builder title(String text) {
            lines.add(Component.literal(text).withStyle(ChatFormatting.BOLD));
            return this;
        }

        public Builder line(String text) {
            lines.add(Component.literal(text).withStyle(ChatFormatting.GRAY));
            return this;
        }

        public Builder line(Component text) {
            lines.add(text);
            return this;
        }

        /** Green line with a check symbol. */
        public Builder good(String text) {
            lines.add(Component.literal("+ " + text).withStyle(ChatFormatting.GREEN));
            return this;
        }

        /** Yellow line with a warning symbol. */
        public Builder warn(String text) {
            lines.add(Component.literal("! " + text).withStyle(ChatFormatting.YELLOW));
            return this;
        }

        /** Red line with a cross symbol. */
        public Builder bad(String text) {
            lines.add(Component.literal("x " + text).withStyle(ChatFormatting.RED));
            return this;
        }

        /** Dim italic line, for key hints. */
        public Builder hint(String text) {
            lines.add(Component.literal(text).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            return this;
        }

        public List<Component> lines() {
            return List.copyOf(lines);
        }

        /** All lines joined with newlines, as one component. */
        public Component component() {
            MutableComponent out = Component.empty();
            for (int i = 0; i < lines.size(); i++) {
                if (i > 0) out.append("\n");
                out.append(lines.get(i));
            }
            return out;
        }

        public Tooltip build() {
            return Tooltip.create(component());
        }
    }
}
