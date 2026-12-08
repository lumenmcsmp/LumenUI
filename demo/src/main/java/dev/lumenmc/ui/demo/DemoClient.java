package dev.lumenmc.ui.demo;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Dev-only mod: a keybind that opens the LumenUI component gallery. */
public class DemoClient implements ClientModInitializer {
    public static final String MOD_ID = "lumenui-demo";

    private static KeyMapping galleryKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        galleryKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key." + MOD_ID + ".gallery", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), category));
        ClientTickEvents.END_CLIENT_TICK.register(DemoClient::onTick);
        DemoOverlays.register();
    }

    private static void onTick(Minecraft mc) {
        while (galleryKey.consumeClick()) {
            mc.setScreenAndShow(new GalleryScreen(mc.gui.screen()));
        }
    }
}
