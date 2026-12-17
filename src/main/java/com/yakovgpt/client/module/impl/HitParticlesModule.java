package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HitParticlesModule extends Module {
    private final ModeSetting style = addSetting(new ModeSetting(
            "Style", "Particle effect when nearby visible entities take damage", "Crit",
            "Crit", "Enchant", "Happy"));
    private final Map<UUID, Float> previousHealth = new HashMap<>();

    public HitParticlesModule() {
        super("HitParticles", "Adds cosmetic particles when visible nearby entities take damage", Category.VISUALS);
    }

    @Override
    public void onEnable() {
        previousHealth.clear();
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        var nearby = client.world.getEntitiesByClass(
                LivingEntity.class,
                client.player.getBoundingBox().expand(20.0),
                entity -> entity != client.player && entity.isAlive() && client.player.canSee(entity)
        );

        for (LivingEntity entity : nearby) {
            UUID id = entity.getUuid();
            float health = entity.getHealth();
            Float previous = previousHealth.put(id, health);
            if (previous != null && health < previous - 0.1F) {
                ParticleEffect effect = switch (style.value()) {
                    case "Enchant" -> ParticleTypes.ENCHANT;
                    case "Happy" -> ParticleTypes.HAPPY_VILLAGER;
                    default -> ParticleTypes.CRIT;
                };
                for (int i = 0; i < 7; i++) {
                    double dx = (client.world.random.nextDouble() - 0.5) * 0.6;
                    double dy = client.world.random.nextDouble() * 0.8;
                    double dz = (client.world.random.nextDouble() - 0.5) * 0.6;
                    client.world.addParticle(effect,
                            entity.getX() + dx, entity.getY() + dy, entity.getZ() + dz,
                            0.0, 0.04, 0.0);
                }
            }
        }

        if (previousHealth.size() > 256) previousHealth.clear();
    }

    @Override
    public void onDisable() {
        previousHealth.clear();
    }
}
