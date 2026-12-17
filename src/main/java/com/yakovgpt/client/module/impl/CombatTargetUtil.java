package com.yakovgpt.client.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public final class CombatTargetUtil {
    private CombatTargetUtil() {}

    public static LivingEntity findTarget(MinecraftClient client, double range, double fov,
                                          Predicate<LivingEntity> typeFilter,
                                          boolean includeInvisible, boolean ignoreTeammates,
                                          String priority) {
        if (client.player == null || client.world == null) return null;
        PlayerEntity player = client.player;
        List<LivingEntity> candidates = client.world.getEntitiesByClass(
                LivingEntity.class,
                player.getBoundingBox().expand(range),
                entity -> entity != player
                        && entity.isAlive()
                        && (!(entity instanceof PlayerEntity targetPlayer) || !targetPlayer.isSpectator())
                        && typeFilter.test(entity)
                        && (includeInvisible || !entity.isInvisibleTo(player))
                        && (!ignoreTeammates || !player.isTeammate(entity))
                        && angleTo(player, entity) <= fov * 0.5
        );

        Comparator<LivingEntity> comparator = switch (priority) {
            case "Health" -> Comparator.comparingDouble(LivingEntity::getHealth);
            case "Angle" -> Comparator.comparingDouble(entity -> angleTo(player, entity));
            default -> Comparator.comparingDouble(player::squaredDistanceTo);
        };
        return candidates.stream().min(comparator).orElse(null);
    }

    public static double angleTo(PlayerEntity player, LivingEntity target) {
        Vec3d delta = target.getEyePos().subtract(player.getEyePos());
        double targetYaw = Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0;
        return Math.abs(wrapDegrees(targetYaw - player.getYaw()));
    }

    public static void rotate(MinecraftClient client, LivingEntity target, double smoothness) {
        if (client.player == null || target == null) return;
        PlayerEntity player = client.player;
        Vec3d delta = target.getEyePos().subtract(player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float desiredYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float desiredPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        double factor = Math.max(0.01, Math.min(1.0, smoothness));
        player.setYaw(player.getYaw() + (float) (wrapDegrees(desiredYaw - player.getYaw()) * factor));
        player.setPitch(player.getPitch() + (float) (wrapDegrees(desiredPitch - player.getPitch()) * factor));
    }

    public static void attack(MinecraftClient client, LivingEntity target) {
        if (client.player == null || client.interactionManager == null || target == null) return;
        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
    }

    public static boolean isHostile(LivingEntity entity) {
        return entity instanceof HostileEntity;
    }

    public static boolean isPlayer(LivingEntity entity) {
        return entity instanceof PlayerEntity;
    }

    public static float wrapDegrees(double angle) {
        float wrapped = (float) (angle % 360.0);
        if (wrapped >= 180.0F) wrapped -= 360.0F;
        if (wrapped < -180.0F) wrapped += 360.0F;
        return wrapped;
    }
}
