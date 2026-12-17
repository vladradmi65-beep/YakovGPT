package com.yakovgpt.client.hud;

import com.yakovgpt.client.module.ModuleManager;
import com.yakovgpt.client.module.impl.EntityESPModule;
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

public final class WorldVisualRenderer {
    private WorldVisualRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!ModuleManager.isEnabled("EntityESP")) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null
                    || context.matrixStack() == null || context.consumers() == null) return;

            EntityESPModule module = (EntityESPModule) ModuleManager.get("EntityESP");
            if (module == null) return;

            MatrixStack matrices = context.matrixStack();
            VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());
            Vec3d camera = context.camera().getPos();
            double maxDistance = module.range.number();

            var entities = client.world.getEntitiesByClass(
                    LivingEntity.class,
                    client.player.getBoundingBox().expand(maxDistance),
                    entity -> entity != client.player && entity.isAlive()
            );

            for (LivingEntity entity : entities) {
                boolean player = entity instanceof PlayerEntity;
                boolean mob = entity instanceof HostileEntity;
                if ((!player && !mob) || (player && !module.includesPlayer())
                        || (mob && !module.includesMob())) continue;

                if (!client.player.canSee(entity)) continue;

                Box cameraRelativeBox = entity.getBoundingBox().offset(
                        -camera.x, -camera.y, -camera.z).expand(0.025);
                if (player) {
                    VertexRendering.drawBox(matrices, lines, cameraRelativeBox,
                            0.28F, 0.78F, 1.0F, 0.95F);
                } else {
                    VertexRendering.drawBox(matrices, lines, cameraRelativeBox,
                            1.0F, 0.34F, 0.38F, 0.95F);
                }
            }
        });
    }
}
