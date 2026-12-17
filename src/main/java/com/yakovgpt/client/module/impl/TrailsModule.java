package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public final class TrailsModule extends Module {
    private final ModeSetting style = addSetting(new ModeSetting(
            "Style", "Particle style for the movement trail", "End Rod",
            "End Rod", "Portal", "Enchant", "Happy"));
    private final NumberSetting density = addSetting(new NumberSetting(
            "Density", "Particles spawned for each movement step", 2.0, 1.0, 6.0, 1.0));

    private double lastX;
    private double lastY;
    private double lastZ;
    private int ticks;

    public TrailsModule() {
        super("Trails", "Leaves a configurable particle trail while moving", Category.VISUALS);
    }

    @Override
    public void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            lastX = client.player.getX();
            lastY = client.player.getY() + 0.15;
            lastZ = client.player.getZ();
        }
        ticks = 0;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;

        double x = client.player.getX();
        double y = client.player.getY() + 0.15;
        double z = client.player.getZ();
        double dx = x - lastX;
        double dy = y - lastY;
        double dz = z - lastZ;
        double distanceSq = dx * dx + dy * dy + dz * dz;

        if (distanceSq > 36.0) {
            lastX = x;
            lastY = y;
            lastZ = z;
            return;
        }
        if (distanceSq < 0.0025 || ++ticks % 2 != 0) return;

        ParticleEffect effect = switch (style.value()) {
            case "Portal" -> ParticleTypes.PORTAL;
            case "Enchant" -> ParticleTypes.ENCHANT;
            case "Happy" -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.END_ROD;
        };

        int amount = density.number().intValue();
        for (int i = 0; i < amount; i++) {
            double offset = (i + 1.0) / (amount + 1.0);
            client.world.addParticle(effect,
                    lastX + dx * offset, lastY + dy * offset, lastZ + dz * offset,
                    0.0, 0.015, 0.0);
        }

        lastX = x;
        lastY = y;
        lastZ = z;
    }
}
