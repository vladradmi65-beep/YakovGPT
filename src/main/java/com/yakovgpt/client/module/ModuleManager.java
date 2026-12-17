package com.yakovgpt.client.module;

import com.yakovgpt.client.module.impl.AutoEatModule;
import com.yakovgpt.client.module.impl.AutoInvizkaModule;
import com.yakovgpt.client.module.impl.AutoSprintModule;
import com.yakovgpt.client.module.impl.AutoTotemModule;
import com.yakovgpt.client.module.impl.ChinaHatModule;
import com.yakovgpt.client.module.impl.CommandMacroModule;
import com.yakovgpt.client.module.impl.CpsCounterModule;
import com.yakovgpt.client.module.impl.EntityESPModule;
import com.yakovgpt.client.module.impl.EventHelperModule;
import com.yakovgpt.client.module.impl.FullbrightModule;
import com.yakovgpt.client.module.impl.HitParticlesModule;
import com.yakovgpt.client.module.impl.JumpCirclesModule;
import com.yakovgpt.client.module.impl.TrailsModule;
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

        // PvP category contains player status and equipment information only.
        register(new ToggleModule("CombatInfo", "Shows your health and hunger", Category.COMBAT));
        register(new ToggleModule("ArmorStatus", "Shows your armor durability", Category.COMBAT));
        register(new ToggleModule("TotemCounter", "Counts totems in your inventory", Category.COMBAT));
        register(new ToggleModule("TargetHUD", "Shows information for the entity under your crosshair", Category.COMBAT));

        // PvE and survival helpers.
        register(new EventHelperModule());
        register(new AutoInvizkaModule());
        register(new AutoEatModule());
        register(new ToggleModule("MobCounter", "Counts nearby hostile mobs", Category.PVE));
        register(new WipModule("WorldInfo", "Biome and world details are not implemented yet", Category.PVE));

        // Visual effects and visible-entity outlines.
        register(new FullbrightModule());
        register(new EntityESPModule());
        register(new TrailsModule());
        register(new ChinaHatModule());
        register(new JumpCirclesModule());
        register(new HitParticlesModule());

        // Player and movement helpers.
        register(new AutoSprintModule());
        register(new AutoTotemModule());
        register(new WipModule("AutoTool", "Mining tool helper is not implemented yet", Category.PLAYER));
        register(new WipModule("AutoFish", "Fishing helper is not implemented yet", Category.PLAYER));

        // HUD widgets.
        register(new ToggleModule("Watermark", "Shows the YakovGPT watermark", Category.HUD));
        register(new ToggleModule("ArrayList", "Shows enabled modules", Category.HUD));
        register(new ToggleModule("PotionHUD", "Shows active potion effects", Category.HUD));
        register(new ToggleModule("Coordinates", "Shows player coordinates", Category.HUD));
        register(new ToggleModule("ArmorHUD", "Shows armor durability", Category.HUD));
        register(new ToggleModule("Crosshair", "Draws a clean custom crosshair", Category.HUD));
        register(new ToggleModule("Keystrokes", "Shows movement and action keys", Category.HUD));
        register(new ToggleModule("FPS", "Displays the current frame rate", Category.HUD));
        register(new ToggleModule("Ping", "Displays server latency", Category.HUD));
        register(new ToggleModule("Speedometer", "Displays horizontal movement speed", Category.HUD));
        register(new ToggleModule("Direction", "Displays compass direction and yaw", Category.HUD));
        register(new ToggleModule("SessionTimer", "Displays time since the client was started", Category.HUD));
        register(new ToggleModule("EntityList", "Lists nearby visible players and hostile mobs", Category.HUD));
        register(new CpsCounterModule());

        // Editable one-shot server command macros. Middle-click a module to bind it.
        register(new CommandMacroModule("EventMacro", "event"));
        register(new CommandMacroModule("AuctionMacro", "ah"));
        register(new CommandMacroModule("InvisibilitySearchMacro", "ah search Зелье невидимости"));
        register(new CommandMacroModule("SpawnMacro", "spawn"));
        register(new CommandMacroModule("PvpWarpMacro", "warp pvp"));
        register(new CommandMacroModule("VoteMacro", "vote"));

        register(new PanicModule());
    }

    private static void register(Module module) {
        MODULES.add(module);
    }

    public static List<Module> all() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> byCategory(Category category) {
        return MODULES.stream().filter(module -> module.category() == category).toList();
    }

    public static Module get(String name) {
        return MODULES.stream()
                .filter(module -> module.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static boolean isEnabled(String name) {
        Module module = get(name);
        return module != null && module.enabled();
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

    private static final class ToggleModule extends Module {
        private ToggleModule(String name, String description, Category category) {
            super(name, description, category);
        }
    }

    private static final class WipModule extends Module {
        private WipModule(String name, String description, Category category) {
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
