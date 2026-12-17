package com.yakovgpt.client;

import com.yakovgpt.client.gui.ClickGuiScreen;
import com.yakovgpt.client.gui.BrandedTitleScreen;
import com.yakovgpt.client.gui.StartupScreen;
import com.yakovgpt.client.hud.HudRenderer;
import com.yakovgpt.client.hud.SkyShaderRenderer;
import com.yakovgpt.client.hud.WorldVisualRenderer;
import com.yakovgpt.client.module.ModuleManager;
import com.yakovgpt.client.module.impl.NeuroTrainer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class YakovGPT implements ClientModInitializer {
    public static final String NAME = "YakovGPT Client";
    public static final Logger LOGGER = LoggerFactory.getLogger("yakovgpt");
    private static KeyBinding clickGuiKey;
    private static boolean startupShown;

    @Override
    public void onInitializeClient() {
        ModuleManager.initialize();
        HudRenderer.register();
        WorldVisualRenderer.register();
        SkyShaderRenderer.register();

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.trim().toLowerCase().startsWith(".neuro")) return true;
            String[] args = message.trim().toLowerCase().split("\\s+");
            String result;
            if (args.length < 2) {
                result = "Usage: .neuro start | stop | status | reset";
            } else {
                result = switch (args[1]) {
                    case "start" -> {
                        NeuroTrainer.start();
                        yield "Neuro recording started. Play your fights, then use .neuro stop.";
                    }
                    case "stop" -> {
                        NeuroTrainer.stop();
                        yield NeuroTrainer.status();
                    }
                    case "status" -> NeuroTrainer.status();
                    case "reset" -> {
                        NeuroTrainer.reset();
                        yield "Neuro profile cleared.";
                    }
                    default -> "Usage: .neuro start | stop | status | reset";
                };
            }
            net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal("[YGPT] " + result), false);
            } else {
                LOGGER.info("[YGPT] {}", result);
            }
            return false;
        });

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.yakovgpt.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.yakovgpt"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!startupShown && client.currentScreen == null && client.player == null) {
                startupShown = true;
                client.setScreen(new StartupScreen());
            }
            if (client.currentScreen instanceof StartupScreen startup
                    && startup.isFinished()) {
                client.setScreen(new BrandedTitleScreen());
            }
            while (clickGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            NeuroTrainer.tick(client);
            ModuleManager.tick();
            WorldVisualRenderer.tick();
            HudRenderer.tick(client);
        });

        LOGGER.info("YakovGPT Client initialized for Minecraft 1.21.4");
    }
}
