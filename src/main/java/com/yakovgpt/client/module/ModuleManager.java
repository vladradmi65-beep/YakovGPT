package com.yakovgpt.client.module;

import com.yakovgpt.client.module.impl.AutoSprintModule;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static final Map<Module, Boolean> KEY_STATES = new HashMap<>();
    private static boolean initialized;

    private ModuleManager() {}

    public static void initialize() {
        if (initialized) return;
        initialized = true;

        // PvP panel: non-combat status and HUD utilities.
        register(new BasicModule("CPSCounter", "WIP: click-rate HUD", Category.COMBAT));
        register(new BasicModule("ArmorStatus", "WIP: armor durability HUD", Category.COMBAT));
        register(new BasicModule("TotemCounter", "WIP: inventory item counter", Category.COMBAT));

        // PvE panel: world and mob information utilities.
        register(new BasicModule("MobCounter", "WIP: nearby mob counter", Category.PVE));
        register(new BasicModule("WorldInfo", "WIP: biome and world information", Category.PVE));

        register(new BasicModule("Fullbright", "WIP: world lightmap renderer", Category.VISUALS));
        register(new BasicModule("Trails", "WIP: cosmetic movement trails", Category.VISUALS));
        register(new BasicModule("ChinaHat", "WIP: cosmetic hat renderer", Category.VISUALS));
        register(new BasicModule("JumpCircles", "WIP: cosmetic jump effect", Category.VISUALS));
        register(new BasicModule("SwingAnimation", "WIP: cosmetic hand animation", Category.VISUALS));

        register(new BasicModule("Watermark", "WIP: HUD renderer", Category.HUD));
        register(new BasicModule("ArrayList", "WIP: enabled module list HUD", Category.HUD));
        register(new BasicModule("PotionHUD", "WIP: active effects HUD", Category.HUD));
        register(new BasicModule("ArmorHUD", "WIP: armor status HUD", Category.HUD));
        register(new BasicModule("InventoryHUD", "WIP: inventory preview HUD", Category.HUD));
        register(new BasicModule("CooldownHUD", "WIP: item cooldown HUD", Category.HUD));

        register(new AutoSprintModule());
        register(new BasicModule("AutoTool", "WIP: mining tool helper", Category.PLAYER));
        register(new PanicModule());
    }

    private static void register(Module module) { MODULES.add(module); }

    public static List<Module> all() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> byCategory(Category category) {
        return MODULES.stream().filter(module -> module.category() == category).toList();
    }

    public static void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getWindow() != null && client.currentScreen == null) {
            long window = client.getWindow().getHandle();
            for (Module module : MODULES) {
                if (module.key() == 0) continue;

                boolean down = isKeyDown(window, module.key());
                boolean wasDown = KEY_STATES.getOrDefault(module, false);
                if (down && !wasDown) module.toggle();
                KEY_STATES.put(module, down);
            }
        }

        for (Module module : MODULES) {
            if (module.enabled()) module.onTick();
        }
    }

    private static boolean isKeyDown(long window, int key) {
        if (key <= -100) {
            int mouseButton = -100 - key;
            return mouseButton >= 0 && mouseButton <= 7
                    && GLFW.glfwGetMouseButton(window, mouseButton) == GLFW.GLFW_PRESS;
        }
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }

    private static final class BasicModule extends Module {
        private BasicModule(String name, String description, Category category) {
            super(name, description, category, false);
        }
    }

    private static final class PanicModule extends Module {
        private PanicModule() {
            super("Panic", "Disables all enabled modules", Category.MISC);
        }

        @Override
        public void onEnable() {
            for (Module module : MODULES) {
                if (module != this) module.setEnabled(false);
            }
            setEnabled(false);
        }
    }
}
