package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public final class ChinaHatModule extends Module {
    private final ModeSetting style = addSetting(new ModeSetting(
            "Style", "Particle crown appearance", "End Rod",
            "End Rod", "Portal", "Enchant"));
    private final NumberSetting radius = addSetting(new NumberSetting(
            "Radius", "Ring radius above the player", 0.62, 0.3, 1.1, 0.05));
    private int ticks;

    public ChinaHatModule() {
        super("ChinaHat", "Creates a decorative particle ring above your head", Category.VISUALS);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        if (++ticks % 3 != 0) return;

        ParticleEffect effect = switch (style.value()) {
            case "Portal" -> ParticleTypes.PORTAL;
            case "Enchant" -> ParticleTypes.ENCHANT;
            default -> ParticleTypes.END_ROD;
        };

        double centerY = client.player.getY() + client.player.getHeight() + 0.08;
        double ringRadius = radius.number();
        for (int i = 0; i < 18; i++) {
            double angle = Math.PI * 2.0 * i / 18.0;
            double x = client.player.getX() + Math.cos(angle) * ringRadius;
            double z = client.player.getZ() + Math.sin(angle) * ringRadius;
            client.world.addParticle(effect, x, centerY, z, 0.0, 0.008, 0.0);
        }
    }
}
