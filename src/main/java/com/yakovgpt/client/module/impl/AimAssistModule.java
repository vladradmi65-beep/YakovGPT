package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public final class AimAssistModule extends Module {
    private final NumberSetting range = addSetting(new NumberSetting(
            "Range", "Maximum target distance", 3.6, 2.0, 5.0, 0.1));
    private final NumberSetting fov = addSetting(new NumberSetting(
            "FOV", "Maximum angular distance from crosshair", 35.0, 10.0, 90.0, 5.0));
    private final NumberSetting strength = addSetting(new NumberSetting(
            "Strength", "Maximum camera assistance", 10.0, 2.0, 20.0, 1.0));
    private final ModeSetting mode = addSetting(new ModeSetting(
            "Mode", "Aim response profile", "Legit", "Legit", "Smooth", "Neuro"));
    private final ModeSetting targets = addSetting(new ModeSetting(
            "Targets", "Allowed target types", "Players", "Players", "Mobs", "All"));

    public AimAssistModule() {
        super("AimAssist", "Subtle camera assistance with a local Neuro profile", Category.COMBAT);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;
        LivingEntity best = null;
        double bestAngle = Double.MAX_VALUE;

        for (LivingEntity entity : client.world.getEntitiesByClass(
                LivingEntity.class, client.player.getBoundingBox().expand(range.number()),
                candidate -> candidate != client.player && candidate.isAlive()
                        && !candidate.isSpectator() && client.player.canSee(candidate))) {
            boolean player = entity instanceof PlayerEntity;
            boolean mob = entity instanceof HostileEntity;
            if ((!player && !mob) || (player && targets.is("Mobs"))
                    || (mob && targets.is("Players"))) continue;
            double dx = entity.getX() - client.player.getX();
            double dz = entity.getZ() - client.player.getZ();
            double dy = entity.getEyeY() - client.player.getEyeY();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            float ty = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            float tp = (float) -Math.toDegrees(Math.atan2(dy, Math.max(1.0E-4, horizontal)));
            double angle = Math.hypot(Math.abs(MathHelper.wrapDegrees(ty - client.player.getYaw())),
                    Math.abs(MathHelper.wrapDegrees(tp - client.player.getPitch())));
            if (angle <= fov.number() * 0.5 && angle < bestAngle) { best = entity; bestAngle = angle; }
        }
        if (best == null) return;

        double dx = best.getX() - client.player.getX();
        double dz = best.getZ() - client.player.getZ();
        double dy = best.getEyeY() - client.player.getEyeY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.max(1.0E-4, horizontal)));
        float profile = mode.is("Neuro") ? NeuroTrainer.assistFactor()
                : mode.is("Smooth") ? 0.065F : 0.04F;
        float factor = Math.min((float) (strength.number() / 100.0), profile);
        client.player.setYaw(client.player.getYaw()
                + MathHelper.wrapDegrees(yaw - client.player.getYaw()) * factor);
        client.player.setPitch(MathHelper.clamp(client.player.getPitch()
                + MathHelper.wrapDegrees(pitch - client.player.getPitch()) * factor, -90.0F, 90.0F));
    }
}
