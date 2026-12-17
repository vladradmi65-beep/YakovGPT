package com.yakovgpt.client.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;

/** Local-only adaptive profile learned from the player's own combat camera movement. */
public final class NeuroTrainer {
    private static boolean recording;
    private static long samples;
    private static double yawTotal, pitchTotal, yawSquares, pitchSquares;
    private static float previousYaw, previousPitch;
    private static boolean hasPrevious;

    private NeuroTrainer() {}
    public static void start() { reset(); recording = true; }
    public static void stop() { recording = false; hasPrevious = false; }
    public static void reset() {
        recording = false; samples = 0;
        yawTotal = pitchTotal = yawSquares = pitchSquares = 0;
        hasPrevious = false;
    }
    public static boolean recording() { return recording; }
    public static long samples() { return samples; }
    public static boolean trained() { return samples >= 30; }

    public static void tick(MinecraftClient client) {
        if (!recording || client.player == null || client.world == null || client.currentScreen != null) {
            hasPrevious = false;
            return;
        }
        float yaw = client.player.getYaw(), pitch = client.player.getPitch();
        if (hasPrevious && client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target
                && target != client.player && target.isAlive() && client.player.canSee(target)) {
            float yd = Math.abs(MathHelper.wrapDegrees(yaw - previousYaw));
            float pd = Math.abs(pitch - previousPitch);
            if (yd <= 35.0F && pd <= 25.0F) {
                yawTotal += yd; pitchTotal += pd;
                yawSquares += yd * yd; pitchSquares += pd * pd;
                samples++;
            }
        }
        previousYaw = yaw; previousPitch = pitch; hasPrevious = true;
    }

    public static float assistFactor() {
        if (!trained()) return 0.07F;
        double ay = yawTotal / samples, ap = pitchTotal / samples;
        double vy = Math.max(0, yawSquares / samples - ay * ay);
        double vp = Math.max(0, pitchSquares / samples - ap * ap);
        double mean = (ay + ap) * 0.5;
        double consistency = 1.0 / (1.0 + Math.sqrt(vy + vp));
        return (float) MathHelper.clamp(0.055 + mean * 0.012 + consistency * 0.025, 0.055, 0.13);
    }

    public static String status() {
        if (recording) return "Neuro: recording " + samples + " combat ticks";
        if (!trained()) return "Neuro: need more samples (" + samples + "/30)";
        return "Neuro: profile ready, " + samples + " samples";
    }
}
