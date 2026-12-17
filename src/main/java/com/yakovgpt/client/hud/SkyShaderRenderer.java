package com.yakovgpt.client.hud;

import com.yakovgpt.client.module.ModuleManager;
import com.yakovgpt.client.module.impl.SkyShaderModule;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public final class SkyShaderRenderer {
    private SkyShaderRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!ModuleManager.isEnabled("SkyShader") || client.world == null
                    || context.matrixStack() == null || context.consumers() == null) return;

            SkyShaderModule module = (SkyShaderModule) ModuleManager.get("SkyShader");
            Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();
            Vec3d camera = context.camera().getPos();
            VertexConsumer quads = context.consumers().getBuffer(RenderLayer.getDebugQuads());
            long time = (long) (System.currentTimeMillis() * module.speed.number());
            float strength = (float) module.intensity.number();

            // Layered, wide aurora ribbons placed high above the camera.
            for (int band = 0; band < 5; band++) {
                double y = camera.y + 54.0 + band * 5.5;
                double drift = Math.sin(time / 1500.0 + band * 1.7) * (8.0 + band * 2.0);
                double wave = Math.sin(time / 2100.0 + band) * 4.0;
                int[] palette = palette(module.style.value(), band, time);
                int alpha = (int) ((24 + (4 - band) * 5) * strength);
                double halfWidth = 76.0 - band * 5.0;
                double z = camera.z + drift;
                double x = camera.x + wave;
                double thickness = 1.2 + band * 0.22;
                quad(quads, matrix,
                        new Vec3d(x - halfWidth, y, z - 25),
                        new Vec3d(x + halfWidth, y, z - 25),
                        new Vec3d(x + halfWidth, y + thickness, z + 25),
                        new Vec3d(x - halfWidth, y + thickness, z + 25),
                        color(palette[0], alpha));
                quad(quads, matrix,
                        new Vec3d(x - halfWidth, y + 0.1, z - 25),
                        new Vec3d(x + halfWidth, y + 0.1, z - 25),
                        new Vec3d(x + halfWidth, y + thickness + 0.1, z + 25),
                        new Vec3d(x - halfWidth, y + thickness + 0.1, z + 25),
                        color(palette[1], Math.max(4, alpha / 2)));
            }

            if (module.stars.enabled()) {
                for (int i = 0; i < 90; i++) {
                    double angle = (i * 2.399963229728653) % (Math.PI * 2.0);
                    double radius = 22.0 + (i % 13) * 4.0;
                    double x = camera.x + Math.cos(angle) * radius;
                    double z = camera.z + Math.sin(angle) * radius;
                    double y = camera.y + 65.0 + (i % 9) * 3.0;
                    int twinkle = (int) (70 + 90 * (0.5 + 0.5 * Math.sin(time / 330.0 + i)));
                    Vec3d p = new Vec3d(x, y, z);
                    quad(quads, matrix,
                            p.add(-0.10, 0, -0.10), p.add(0.10, 0, -0.10),
                            p.add(0.10, 0, 0.10), p.add(-0.10, 0, 0.10),
                            color(0xDDEBFF, (int) (twinkle * strength)));
                }
            }
        });
    }

    private static int[] palette(String style, int band, long time) {
        return switch (style) {
            case "Nebula" -> new int[]{blend(0x6639B8, 0xD85BFF, band / 5.0),
                    blend(0x1B7BCE, 0xF06AAE, band / 5.0)};
            case "Sunset" -> new int[]{blend(0xFF6B55, 0xFFC66D, band / 5.0),
                    blend(0xB44B9A, 0xFF9C65, band / 5.0)};
            case "Dream" -> new int[]{blend(0x58D9E8, 0xB78BFF, band / 5.0),
                    blend(0x8B75E8, 0xF3A7D8, band / 5.0)};
            default -> {
                float hue = (float) ((time / 9000.0 + band * 0.12) % 1.0);
                yield new int[]{Color.HSBtoRGB(hue, 0.62F, 1.0F) & 0xFFFFFF,
                        Color.HSBtoRGB((hue + 0.12F) % 1.0F, 0.72F, 1.0F) & 0xFFFFFF};
            }
        };
    }

    private static int blend(int a, int b, double amount) {
        double t = Math.max(0.0, Math.min(1.0, amount));
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static int color(int rgb, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix,
                             Vec3d a, Vec3d b, Vec3d c, Vec3d d, int argb) {
        vertex(consumer, matrix, a, argb);
        vertex(consumer, matrix, b, argb);
        vertex(consumer, matrix, c, argb);
        vertex(consumer, matrix, d, argb);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Vec3d p, int argb) {
        consumer.vertex(matrix, (float) p.x, (float) p.y, (float) p.z)
                .color((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, (argb >>> 24) & 255)
                .normal(0.0F, 1.0F, 0.0F);
    }
}
