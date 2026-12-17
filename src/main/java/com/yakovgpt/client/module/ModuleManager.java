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
        register("AutoSprint", "Automatically maintains sprint", Category.PLAYER);
        register("Fullbright", "Improves world visibility", Category.VISUALS);
        register("EntityESP", "Entity highlighting framework", Category.VISUALS);
        register("TargetESP", "Target highlight renderer", Category.VISUALS);
        register("Trails", "Player movement trail renderer", Category.VISUALS);
        register("ChinaHat", "Cosmetic hat renderer", Category.VISUALS);
        register("JumpCircles", "Jump effect renderer", Category.VISUALS);
        register("SwingAnimation", "Custom hand animation", Category.VISUALS);
        register("AimAssist", "Configurable aim assistance module", Category.COMBAT);
        register("KillAura", "Configurable combat automation module", Category.COMBAT);
        register("Watermark", "Client branding HUD", Category.HUD);
        register("ArrayList", "Enabled module list HUD", Category.HUD);
        register("PotionHUD", "Active effects HUD", Category.HUD);
        register("TargetHUD", "Target information HUD", Category.HUD);
        register("ArmorHUD", "Armor status HUD", Category.HUD);
        register("InventoryHUD", "Inventory preview HUD", Category.HUD);
        register("CooldownHUD", "Item cooldown HUD", Category.HUD);
        register("CPSCounter", "Clicks per second HUD", Category.HUD);
        register("TotemCounter", "Totem count HUD", Category.HUD);
        register("AutoTool", "Tool selection helper", Category.PLAYER);
        register("Panic", "Quickly disables enabled modules", Category.MISC);
    }

    private static void register(String name, String description, Category category) {
        MODULES.add(new BasicModule(name, description, category));
    }
    public static List<Module> all() { return Collections.unmodifiableList(MODULES); }
    public static List<Module> byCategory(Category category) {
        return MODULES.stream().filter(m -> m.category() == category).toList();
    }
    public static void tick() {
        for (Module module : MODULES) if (module.enabled()) module.onTick();
    }
    private static final class BasicModule extends Module {
        private BasicModule(String n, String d, Category c) { super(n, d, c); }
        @Override public void onEnable() {
            if (name().equals("Panic")) {
                for (Module module : MODULES) if (module != this) module.setEnabled(false);
                setEnabled(false);
            }
        }
    }
}
