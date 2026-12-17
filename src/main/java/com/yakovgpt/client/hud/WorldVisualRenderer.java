package com.yakovgpt.client.hud;

import com.yakovgpt.client.module.ModuleManager;
import com.yakovgpt.client.module.impl.ChinaHatModule;
import com.yakovgpt.client.module.impl.EntityESPModule;
import com.yakovgpt.client.module.impl.JumpCirclesModule;
import com.yakovgpt.client.module.impl.TrailsModule;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class WorldVisualRenderer {
    private record TrailPoint(Vec3d position, long time) {}
    private record JumpRing(Vec3d position, long time) {}

    private static final Deque<TrailPoint> TRAIL = new ArrayDeque<>();
    private static final List<JumpRing> JUMP_RINGS = new ArrayList<>();
    private static net.minecraft.client.world.ClientWorld lastWorld;
    private static boolean wasGrounded = true;

    private WorldVisualRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null
                    || context.matrixStack() == null || context.consumers() == null) return;

            MatrixStack matrices = context.matrixStack();
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            Vec3d camera = context.camera().getPos();
            VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());

            renderEntityEsp(client, matrices, lines, camera);
            renderTrail(lines, matrix, camera);
            renderJumpRings(lines, matrix, camera);
            renderChinaHat(client, context.consumers(), lines, matrix, camera);
        });
    }

    public static void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            TRAIL.clear();
            JUMP_RINGS.clear();
            lastWorld = null;
            wasGrounded = true;
            return;
        }

        if (lastWorld != client.world) {
            TRAIL.clear();
            JUMP_RINGS.clear();
            lastWorld = client.world;
            wasGrounded = client.player.isOnGround();
        }

        long now = System.currentTimeMillis();
        if (ModuleManager.isEnabled("Trails")) {
            Vec3d current = new Vec3d(client.player.getX(),
                    client.player.getY() + 0.08, client.player.getZ());
            TrailPoint previous = TRAIL.peekLast();
            if (previous == null || previous.position().squaredDistanceTo(current) >= 0.0016) {
                TRAIL.addLast(new TrailPoint(current, now));
            }
            TrailsModule module = (TrailsModule) ModuleManager.get("Trails");
            long lifetime = (long) (module.lifetime.number() * 1000.0);
            while (!TRAIL.isEmpty() && now - TRAIL.peekFirst().time() > lifetime) TRAIL.removeFirst();
            while (TRAIL.size() > 120) TRAIL.removeFirst();
        } else {
            TRAIL.clear();
        }

        boolean grounded = client.player.isOnGround();
        if (ModuleManager.isEnabled("JumpCircles") && wasGrounded
                && !grounded && client.player.getVelocity().y > 0.08) {
            JUMP_RINGS.add(new JumpRing(new Vec3d(client.player.getX(),
                    client.player.getY() + 0.025, client.player.getZ()), now));
            while (JUMP_RINGS.size() > 8) JUMP_RINGS.remove(0);
        }
        wasGrounded = grounded;

        if (!ModuleManager.isEnabled("JumpCircles")) {
            JUMP_RINGS.clear();
        } else {
            JumpCirclesModule module = (JumpCirclesModule) ModuleManager.get("JumpCircles");
            long duration = (long) (module.duration.number() * 1000.0);
            JUMP_RINGS.removeIf(ring -> now - ring.time() > duration);
        }
    }

    private static void renderEntityEsp(MinecraftClient client, MatrixStack matrices,
                                        VertexConsumer lines, Vec3d camera) {
        if (!ModuleManager.isEnabled("EntityESP")) return;
        EntityESPModule module = (EntityESPModule) ModuleManager.get("EntityESP");
        if (module == null) return;

        var entities = client.world.getEntitiesByClass(LivingEntity.class,
                client.player.getBoundingBox().expand(module.range.number()),
                entity -> entity != client.player && entity.isAlive());
        for (LivingEntity entity : entities) {
            boolean player = entity instanceof PlayerEntity;
            boolean mob = entity instanceof HostileEntity;
            if ((!player && !mob) || (player && !module.includesPlayer())
                    || (mob && !module.includesMob())) continue;
            if (!client.player.canSee(entity)) continue;

            Box box = entity.getBoundingBox().offset(-camera.x, -camera.y, -camera.z).expand(0.025);
            int rgb = rainbowRgb((long) (client.player.distanceTo(entity) * 90.0));
            VertexRendering.drawBox(matrices, lines, box,
                    ((rgb >> 16) & 255) / 255.0F,
                    ((rgb >> 8) & 255) / 255.0F,
                    (rgb & 255) / 255.0F, 1.0F);
        }
    }

    private static void renderTrail(VertexConsumer lines, Matrix4f matrix, Vec3d camera) {
        if (!ModuleManager.isEnabled("Trails") || TRAIL.size() < 2) return;
        TrailsModule module = (TrailsModule) ModuleManager.get("Trails");
        List<TrailPoint> points = new ArrayList<>(TRAIL);
        long now = System.currentTimeMillis();
        long lifetime = (long) (module.lifetime.number() * 1000.0);

        for (int i = 1; i < points.size(); i++) {
            TrailPoint first = points.get(i - 1);
            TrailPoint second = points.get(i);
            Vec3d movement = second.position().subtract(first.position());
            double horizontal = Math.sqrt(movement.x * movement.x + movement.z * movement.z);
            if (horizontal < 1.0E-5) continue;
            Vec3d side = new Vec3d(-movement.z / horizontal, 0.0,
                    movement.x / horizontal).multiply(module.width.number());
            double age = Math.max(0.0, now - second.time());
            int alpha = (int) (220.0 * Math.max(0.12, 1.0 - age / Math.max(1.0, lifetime)));
            Vec3d a = first.position().subtract(camera);
            Vec3d b = second.position().subtract(camera);
            for (int strip = -4; strip <= 4; strip++) {
                double amount = strip / 4.0;
                Vec3d offset = side.multiply(amount);
                int stripAlpha = (int) (alpha * (1.0 - Math.abs(amount) * 0.48));
                drawLine(lines, matrix, a.add(offset), b.add(offset),
                        rainbowColor(second.time(), strip * 85L, stripAlpha));
            }
        }
    }

    private static void renderJumpRings(VertexConsumer lines, Matrix4f matrix, Vec3d camera) {
        if (!ModuleManager.isEnabled("JumpCircles")) return;
        JumpCirclesModule module = (JumpCirclesModule) ModuleManager.get("JumpCircles");
        long now = System.currentTimeMillis();
        long duration = (long) (module.duration.number() * 1000.0);
        for (JumpRing ring : JUMP_RINGS) {
            double progress = Math.max(0.0, Math.min(1.0, (now - ring.time()) / (double) duration));
            double radius = module.size.number() * (0.18 + progress * 0.82);
            int alpha = (int) (235.0 * (1.0 - progress));
            Vec3d center = ring.position().subtract(camera);
            for (int layer = 0; layer < 5; layer++) {
                drawRainbowCircle(lines, matrix, center.add(0.0, layer * 0.012, 0.0),
                        radius * (1.0 - layer * 0.095), ring.time(),
                        Math.max(0, alpha - layer * 24), 72);
            }
        }
    }

    private static void renderChinaHat(MinecraftClient client,
                                       net.minecraft.client.render.VertexConsumerProvider consumers,
                                       VertexConsumer lines, Matrix4f matrix, Vec3d camera) {
        if (!ModuleManager.isEnabled("ChinaHat")) return;
        ChinaHatModule module = (ChinaHatModule) ModuleManager.get("ChinaHat");
        double radius = module.radius.number();
        double height = module.height.number();
        Vec3d base = new Vec3d(client.player.getX(),
                client.player.getY() + client.player.getHeight() + 0.035,
                client.player.getZ()).subtract(camera);
        Vec3d apex = base.add(0.0, height, 0.0);
        long now = System.currentTimeMillis();

        // A single triangle fan fills the complete conical surface, with a moving rainbow gradient.
        VertexConsumer surface = consumers.getBuffer(RenderLayer.getDebugTriangleFan());
        putVertex(surface, matrix, apex, hatColor(module.color.value(), now, 0L, 150));
        final int segments = 128;
        for (int i = 0; i <= segments; i++) {
            double angle = Math.PI * 2.0 * i / segments;
            Vec3d rim = base.add(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius);
            putVertex(surface, matrix, rim, hatColor(module.color.value(), now, i * 31L, 175));
        }

        // Fill the brim as a separate translucent annulus, then outline its two edges.
        VertexConsumer brim = consumers.getBuffer(RenderLayer.getDebugQuads());
        double outerRadius = radius * 1.10;
        double innerRadius = radius * 0.94;
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2.0 * i / segments;
            double a1 = Math.PI * 2.0 * (i + 1) / segments;
            Vec3d outer0 = base.add(Math.cos(a0) * outerRadius, 0.0, Math.sin(a0) * outerRadius);
            Vec3d outer1 = base.add(Math.cos(a1) * outerRadius, 0.0, Math.sin(a1) * outerRadius);
            Vec3d inner1 = base.add(Math.cos(a1) * innerRadius, 0.0, Math.sin(a1) * innerRadius);
            Vec3d inner0 = base.add(Math.cos(a0) * innerRadius, 0.0, Math.sin(a0) * innerRadius);
            int color = hatColor(module.color.value(), now, i * 31L, 215);
            putVertex(brim, matrix, outer0, color);
            putVertex(brim, matrix, outer1, color);
            putVertex(brim, matrix, inner1, color);
            putVertex(brim, matrix, inner0, color);
        }

        drawHatCircle(lines, matrix, base, outerRadius, module.color.value(), now + 280, 255, segments);
        drawHatCircle(lines, matrix, base, innerRadius, module.color.value(), now + 120, 205, segments);
        for (int i = 0; i < 32; i++) {
            double angle = Math.PI * 2.0 * i / 32.0;
            Vec3d rim = base.add(Math.cos(angle) * innerRadius, 0.0, Math.sin(angle) * innerRadius);
            drawLine(lines, matrix, rim, apex, hatColor(module.color.value(), now, i * 110L, 205));
        }
    }

    private static void drawHatCircle(VertexConsumer lines, Matrix4f matrix, Vec3d center,
                                      double radius, String mode, long seed, int alpha, int segments) {
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2.0 * i / segments;
            double a1 = Math.PI * 2.0 * (i + 1) / segments;
            Vec3d p0 = center.add(Math.cos(a0) * radius, 0.0, Math.sin(a0) * radius);
            Vec3d p1 = center.add(Math.cos(a1) * radius, 0.0, Math.sin(a1) * radius);
            drawLine(lines, matrix, p0, p1, hatColor(mode, seed, i * 30L, alpha));
        }
    }

    private static int hatColor(String mode, long seed, long offset, int alpha) {
        int rgb;
        if ("Rainbow".equalsIgnoreCase(mode)) {
            float hue = ((System.currentTimeMillis() % 5200L) + seed + offset) / 5200.0F;
            rgb = java.awt.Color.HSBtoRGB(hue, 0.88F, 1.0F) & 0xFFFFFF;
        } else {
            int base = switch (mode) {
                case "Purple" -> 0xA875FF;
                case "Sunset" -> 0xFF7A9B;
                case "White" -> 0xF2F6FF;
                default -> 0x55DFFF;
            };
            double pulse = 0.82 + 0.18 * (0.5 + 0.5 * Math.sin((seed + offset) / 850.0));
            int r = (int) (((base >> 16) & 255) * pulse);
            int g = (int) (((base >> 8) & 255) * pulse);
            int b = (int) ((base & 255) * pulse);
            rgb = (r << 16) | (g << 8) | b;
        }
        return (Math.max(0, Math.min(255, alpha)) << 24) | rgb;
    }
    private static void putVertex(VertexConsumer consumer, Matrix4f matrix, Vec3d point, int argb) {
        int alpha = (argb >>> 24) & 255;
        int red = (argb >>> 16) & 255;
        int green = (argb >>> 8) & 255;
        int blue = argb & 255;
        consumer.vertex(matrix, (float) point.x, (float) point.y, (float) point.z)
                .color(red, green, blue, alpha).normal(0.0F, 1.0F, 0.0F);
    }

    private static void drawRainbowCircle(VertexConsumer lines, Matrix4f matrix, Vec3d center,
                                          double radius, long seed, int alpha, int segments) {
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2.0 * i / segments;
            double a1 = Math.PI * 2.0 * (i + 1) / segments;
            Vec3d p0 = center.add(Math.cos(a0) * radius, 0.0, Math.sin(a0) * radius);
            Vec3d p1 = center.add(Math.cos(a1) * radius, 0.0, Math.sin(a1) * radius);
            drawLine(lines, matrix, p0, p1, rainbowColor(seed, i * 30L, alpha));
        }
    }

    private static int rainbowRgb(long offset) {
        float hue = (System.currentTimeMillis() % 5000L + offset) / 5000.0F;
        return java.awt.Color.HSBtoRGB(hue, 0.86F, 1.0F) & 0xFFFFFF;
    }

    private static int rainbowColor(long seed, long offset, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | rainbowRgb(seed + offset);
    }

    private static void drawLine(VertexConsumer consumer, Matrix4f matrix,
                                 Vec3d from, Vec3d to, int argb) {
        int alpha = (argb >>> 24) & 255;
        int red = (argb >>> 16) & 255;
        int green = (argb >>> 8) & 255;
        int blue = argb & 255;
        consumer.vertex(matrix, (float) from.x, (float) from.y, (float) from.z)
                .color(red, green, blue, alpha).normal(0.0F, 1.0F, 0.0F);
        consumer.vertex(matrix, (float) to.x, (float) to.y, (float) to.z)
                .color(red, green, blue, alpha).normal(0.0F, 1.0F, 0.0F);
    }
}
