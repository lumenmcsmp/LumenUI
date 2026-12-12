package dev.lumenmc.ui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumenmc.ui.hub.HubScreens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/**
 * Entrypoint of the LumenUI library. Besides the API it opens the Lumen hub (settings of every Lumen mod, and the keys
 * page): {@code /lumenui}, {@code /lumenui keys}, or a key that is unbound until the player picks one in Controls.
 */
public class LumenUIClient implements ClientModInitializer {
    public static final String MOD_ID = "lumenui";

    /** What to open on the next tick: the chat screen closes after a command and would close ours with it. */
    private static Supplier<net.minecraft.client.gui.screens.Screen> pending;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        KeyMapping hubKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lumenui.hub", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> dispatcher.register(
                ClientCommands.literal("lumenui")
                        .executes(ctx -> { pending = () -> HubScreens.hub(null); return 1; })
                        .then(ClientCommands.literal("keys").executes(ctx -> { pending = () -> HubScreens.keys(null); return 1; }))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (pending != null) {
                Supplier<net.minecraft.client.gui.screens.Screen> s = pending;
                pending = null;
                mc.setScreenAndShow(s.get());
            }
            while (hubKey.consumeClick()) mc.setScreenAndShow(HubScreens.hub(mc.gui.screen()));
        });
    }
}
