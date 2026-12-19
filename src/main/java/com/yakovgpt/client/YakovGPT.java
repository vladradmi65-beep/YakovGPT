package com.yakovgpt.client;

import com.yakovgpt.client.gui.ClickGuiScreen;
import com.yakovgpt.client.gui.WatermarkOverlay;
import com.yakovgpt.client.render.WorldVisuals;
import com.yakovgpt.client.audio.MusicPlayer;
import com.yakovgpt.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class YakovGPT implements ClientModInitializer {
    public static final String NAME = "YakovGPT Client";
    public static final Logger LOGGER = LoggerFactory.getLogger("yakovgpt");
    private static KeyBinding clickGuiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.initialize();
        WatermarkOverlay.register();
        WorldVisuals.register();
        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.yakovgpt.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.yakovgpt"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clickGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            ModuleManager.tick();
            MusicPlayer.tick(client);
        });
        LOGGER.info("YakovGPT Client initialized for Minecraft 1.21.4");
    }
}
