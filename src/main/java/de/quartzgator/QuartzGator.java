package de.quartzgator;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class QuartzGator implements ClientModInitializer {
    public static KeyMapping menuKey;
    public static KeyMapping lockKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.quartzgator.menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        lockKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.quartzgator.lock",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        Effects.register();
        WorldVisuals.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new MenuScreen());
            }
        });
    }
}
