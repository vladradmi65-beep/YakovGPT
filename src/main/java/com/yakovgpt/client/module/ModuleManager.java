package com.yakovgpt.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private static boolean initialized;

    private ModuleManager() {}

    public static void initialize() {
        if (initialized) return;
        initialized = true;

        register("EntityESP", "Filled entity boxes visible through walls", Category.VISUALS);
        register("TargetESP", "Bright highlight for the entity under crosshair", Category.VISUALS);
        register("Tracers", "Lines from view to entities, including behind walls", Category.VISUALS);
        register("Trails", "Rainbow movement ribbon effect", Category.VISUALS);
        register("ChinaHat", "Cosmetic filled cone and brim", Category.VISUALS);
        register("JumpCircles", "Colorful rings on landing and jumping", Category.VISUALS);
        register("ItemESP", "Dropped item boxes visible through walls", Category.VISUALS);
        register("BlockESP", "Highlight selected block types", Category.VISUALS);
        register("Fullbright", "Increase world visibility", Category.VISUALS);
        register("SwingAnimation", "Custom first-person hand animation", Category.VISUALS);

        register("HvHHelper", "PvP dashboard: target, health, armor, totems, cooldowns and ping", Category.COMBAT);

        register("Watermark", "YakovGPT logo and FPS overlay", Category.HUD);
        register("Coordinates", "XYZ, block position and yaw", Category.HUD);
        register("ArrayList", "List of enabled client modules", Category.HUD);
        register("PotionHUD", "Active potion effects and duration", Category.HUD);
        register("TargetHUD", "Target health and distance information", Category.HUD);
        register("ArmorHUD", "Armor icons and durability", Category.HUD);
        register("InventoryHUD", "Inventory slot preview", Category.HUD);
        register("CooldownHUD", "Pearl and golden apple cooldown indicators", Category.HUD);
        register("CPSCounter", "Left and right click counter", Category.HUD);
        register("RangeHUD", "Distance readout for the selected target", Category.HUD);
        register("TotemCounter", "Totem count display", Category.HUD);
        register("KeyStrokes", "WASD, jump and mouse input overlay", Category.HUD);

        register("AutoSprint", "Convenience sprint toggle", Category.PLAYER);
        register("AutoTool", "Tool selection helper", Category.PLAYER);
        register("AutoRespawn", "Respawn convenience option", Category.PLAYER);
        register("Music", "Loop a user-provided OGG track", Category.MISC);
        register("Panic", "Disable all enabled client modules", Category.MISC);
    }

    private static void register(String name, String description, Category category) {
        BasicModule module = new BasicModule(name, description, category);
        if ("Watermark".equals(name) || "Coordinates".equals(name) || "EntityESP".equals(name)) module.setEnabled(true);
        MODULES.add(module);
    }

    public static List<Module> all() { return Collections.unmodifiableList(MODULES); }

    public static boolean isEnabled(String name) {
        return MODULES.stream().anyMatch(module -> module.name().equals(name) && module.enabled());
    }

    public static List<Module> byCategory(Category category) {
        return MODULES.stream().filter(module -> module.category() == category).toList();
    }

    public static void tick() {
        for (Module module : MODULES) if (module.enabled()) module.onTick();
    }

    private static final class BasicModule extends Module {
        private BasicModule(String name, String description, Category category) {
            super(name, description, category);
        }

        @Override
        public void onEnable() {
            if (name().equals("Panic")) {
                for (Module module : MODULES) if (module != this) module.setEnabled(false);
                setEnabled(false);
            }
        }
    }
}
