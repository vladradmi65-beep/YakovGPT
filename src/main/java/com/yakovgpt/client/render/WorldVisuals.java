package com.yakovgpt.client.render;

import com.yakovgpt.client.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class WorldVisuals {
    private static final double MAX_RANGE_SQUARED = 64.0 * 64.0;
    private static final RenderLayer WALL_FILL = RenderLayer.getDebugFilledBox();
    private static final RenderLayer WALL_LINES = RenderLayer.getDebugLineStrip(2.0);

    private WorldVisuals() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(WorldVisuals::render);
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        boolean entityEsp = ModuleManager.isEnabled("EntityESP");
        boolean itemEsp = ModuleManager.isEnabled("ItemESP");
        boolean tracers = ModuleManager.isEnabled("Tracers");
        boolean targetEsp = ModuleManager.isEnabled("TargetESP");
        if (!entityEsp && !itemEsp && !tracers && !targetEsp) return;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        Vec3d camera = context.camera().getPos();
        matrices.push();
        try {
            matrices.translate(-camera.x, -camera.y, -camera.z);
            MatrixStack.Entry matrix = matrices.peek();

            VertexConsumer fills = (entityEsp || itemEsp || targetEsp)
                    ? consumers.getBuffer(WALL_FILL) : null;
            VertexConsumer lines = tracers
                    ? consumers.getBuffer(WALL_LINES) : null;

            Entity aimedEntity = null;
            if (targetEsp && client.crosshairTarget instanceof EntityHitResult hit) {
                aimedEntity = hit.getEntity();
            }

            if (fills == null && lines == null) return;

            if (fills != null && aimedEntity != null && aimedEntity != client.player
                    && aimedEntity.isAlive()) {
                Box targetBox = aimedEntity.getBoundingBox().expand(0.08);
                VertexRendering.drawFilledBox(matrices, fills,
                        targetBox.minX, targetBox.minY, targetBox.minZ,
                        targetBox.maxX, targetBox.maxY, targetBox.maxZ,
                        0.72F, 0.24F, 1.0F, 0.24F);
            }

            boolean firstTracer = true;
            for (Entity entity : client.world.getEntities()) {
                if (entity == client.player || !entity.isAlive()
                        || entity.squaredDistanceTo(client.player) > MAX_RANGE_SQUARED) {
                    continue;
                }

                if (entity instanceof LivingEntity living) {
                    if (entityEsp && fills != null && !(living instanceof PlayerEntity && living.isSpectator())) {
                        int color = colorFor(living);
                        Box box = living.getBoundingBox().expand(0.035);
                        VertexRendering.drawFilledBox(matrices, fills,
                                box.minX, box.minY, box.minZ,
                                box.maxX, box.maxY, box.maxZ,
                                red(color), green(color), blue(color), 0.12F);
                    }

                    if (tracers && lines != null) {
                        Vec3d point = living.getPos().add(0.0, living.getHeight() * 0.55, 0.0);
                        if (firstTracer) {
                            addVertex(lines, matrix, camera, 0xB39F76FF);
                            firstTracer = false;
                        } else {
                            addVertex(lines, matrix, camera, 0xB39F76FF);
                        }
                        addVertex(lines, matrix, point, colorFor(living));
                        addVertex(lines, matrix, camera, 0xB39F76FF);
                    }
                } else if (entity instanceof ItemEntity item && itemEsp && fills != null) {
                    Box box = item.getBoundingBox().expand(0.04);
                    VertexRendering.drawFilledBox(matrices, fills,
                            box.minX, box.minY, box.minZ,
                            box.maxX, box.maxY, box.maxZ,
                            1.0F, 0.78F, 0.22F, 0.25F);
                }
            }
        } finally {
            matrices.pop();
        }
    }

    private static void addVertex(VertexConsumer consumer, MatrixStack.Entry matrix, Vec3d pos, int color) {
        consumer.vertex(matrix, (float) pos.x, (float) pos.y, (float) pos.z)
                .color((color >>> 16) & 255, (color >>> 8) & 255, color & 255, (color >>> 24) & 255);
    }

    private static int colorFor(LivingEntity entity) {
        if (entity instanceof HostileEntity) return 0xFFFF626F;
        if (entity instanceof PlayerEntity) return 0xFFB779FF;
        if (entity instanceof PassiveEntity) return 0xFF62D8F2;
        return 0xFFFFC36C;
    }

    private static float red(int color) { return ((color >>> 16) & 255) / 255.0F; }
    private static float green(int color) { return ((color >>> 8) & 255) / 255.0F; }
    private static float blue(int color) { return (color & 255) / 255.0F; }
}
