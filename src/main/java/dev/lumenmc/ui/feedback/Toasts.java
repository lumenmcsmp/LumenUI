package dev.lumenmc.ui.feedback;

import org.jetbrains.annotations.ApiStatus;
import dev.lumenmc.ui.logic.ToastGate;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/**
 * Pop-ups in the corner: info, success, warning, error. Each kind has a colored title with a symbol, so the meaning
 * does not depend on color alone. Repeats of the same text inside two seconds are dropped. Vanilla queues the rest.
 */
@ApiStatus.Experimental
public final class Toasts {
    public enum Kind {
        INFO("i", ChatFormatting.AQUA), SUCCESS("+", ChatFormatting.GREEN),
        WARN("!", ChatFormatting.YELLOW), ERROR("x", ChatFormatting.RED);

        private final String symbol;
        private final ChatFormatting color;

        Kind(String symbol, ChatFormatting color) {
            this.symbol = symbol;
            this.color = color;
        }

        Component decorate(Component title) {
            return Component.literal("[" + symbol + "] ").append(title).withStyle(color);
        }
    }

    private static final ToastGate GATE = new ToastGate(2000);

    private Toasts() {
    }

    public static void show(Kind kind, Component title, Component message) {
        String key = kind + "|" + title.getString() + "|" + (message == null ? "" : message.getString());
        if (!GATE.allow(key, System.currentTimeMillis())) return;
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> SystemToast.addOrUpdate(mc.gui.toastManager(), new SystemToast.SystemToastId(),
                kind.decorate(title), message));
    }

    public static void info(Component title, Component message) {
        show(Kind.INFO, title, message);
    }

    public static void success(Component title, Component message) {
        show(Kind.SUCCESS, title, message);
    }

    public static void warn(Component title, Component message) {
        show(Kind.WARN, title, message);
    }

    public static void error(Component title, Component message) {
        show(Kind.ERROR, title, message);
    }
}
