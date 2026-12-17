package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public final class JumpCirclesModule extends Module {
    private final ModeSetting style = addSetting(new ModeSetting(
            "Style", "Particle used by the jump ring", "End Rod",
            "End Rod", "Portal", "Enchant"));
    private final NumberSetting size = addSetting(new NumberSetting(
            "Size", "Radius of the jump ring", 0.65, 0.3, 1.4, 0.05));
    private boolean wasGrounded = true;

    public JumpCirclesModule() {
        super("JumpCircles", "Emits a ring of particles when you jump", Category.VISUALS);
    }

    @Override
    public void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        wasGrounded = client.player == null || client.player.isOnGround();
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;

        boolean grounded = client.player.isOnGround();
        if (wasGrounded && !grounded && client.player.getVelocity().y > 0.08) {
            ParticleEffect effect = switch (style.value()) {
                case "Portal" -> ParticleTypes.PORTAL;
                case "Enchant" -> ParticleTypes.ENCHANT;
                default -> ParticleTypes.END_ROD;
            };
            double radius = size.number();
            double y = client.player.getY() + 0.05;
            for (int i = 0; i < 24; i++) {
                double angle = Math.PI * 2.0 * i / 24.0;
                client.world.addParticle(effect,
                        client.player.getX() + Math.cos(angle) * radius,
                        y,
                        client.player.getZ() + Math.sin(angle) * radius,
                        0.0, 0.025, 0.0);
            }
        }
        wasGrounded = grounded;
    }
}
