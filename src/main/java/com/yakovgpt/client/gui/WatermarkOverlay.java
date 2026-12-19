package com.yakovgpt.client.gui;

import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class WatermarkOverlay {
    private static final Identifier LOGO = Identifier.of("yakovgpt", "textures/gui/ygpt_logo.png");
    private static final Identifier LAYER = Identifier.of("yakovgpt", "watermark");
    private static final int PURPLE = 0xFF9B72FF;
    private static final int BLUE = 0xFF51D8F2;
    private static final int PANEL = 0xE90C1020;
    private static final int TEXT = 0xFFF1ECFF;
    private static final int MUTED = 0xFF8492B0;

    private WatermarkOverlay() {}

    public static void register() {
        HudLayerRegistrationCallback.EVENT.register(layeredDrawer ->
                layeredDrawer.attachLayerBefore(IdentifiedLayer.CHAT, LAYER, WatermarkOverlay::render));
    }

    private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        int screenWidth = client.getWindow().getScaledWidth();
        long now = System.currentTimeMillis();
        float pulse = (float) ((Math.sin(now / 650.0) + 1.0) * 0.5);
        int accent = blend(PURPLE, BLUE, pulse);

        if (ModuleManager.isEnabled("Watermark")) drawWatermark(ctx, client, accent);
        if (ModuleManager.isEnabled("Coordinates")) drawCoordinates(ctx, client, accent);
        if (ModuleManager.isEnabled("ArrayList")) drawArrayList(ctx, client, screenWidth, accent);
    }

    private static void drawWatermark(DrawContext ctx, MinecraftClient client, int accent) {
        int x = 8, y = 8, right = x + 212, bottom = y + 50;
        ctx.fill(x - 2, y - 2, right + 2, bottom + 2, 0x503B25A8);
        ctx.fill(x - 1, y - 1, right + 1, bottom + 1, 0x684D36B8);
        ctx.fill(x, y, right, bottom, PANEL);
        ctx.fillGradient(x, y, right, y + 2, PURPLE, BLUE);
        ctx.drawTexture(RenderLayer::getGuiTextured, LOGO,
                x + 6, y + 9, 0.0F, 0.0F, 84, 33, 256, 100);
        ctx.fill(x + 96, y + 8, x + 97, y + 42, 0xFF34415D);
        ctx.drawTextWithShadow(client.textRenderer, "YAKOVGPT", x + 106, y + 10, TEXT);
        ctx.drawTextWithShadow(client.textRenderer,
                "FPS  " + client.getCurrentFps() + "   •   1.21.4", x + 106, y + 23, accent);
        ctx.drawTextWithShadow(client.textRenderer, "FABRIC CLIENT", x + 106, y + 36, MUTED);
        ctx.fillGradient(x, bottom - 1, right, bottom, PURPLE, BLUE);
    }

    private static void drawCoordinates(DrawContext ctx, MinecraftClient client, int accent) {
        var player = client.player;
        BlockPos pos = player.getBlockPos();
        int x = 8, y = 64, right = x + 230, bottom = y + 42;
        drawPanel(ctx, x, y, right, bottom, accent);
        ctx.drawTextWithShadow(client.textRenderer, "COORDINATES", x + 9, y + 6, accent);
        String xyz = String.format(java.util.Locale.ROOT, "X %.1f   Y %.1f   Z %.1f",
                player.getX(), player.getY(), player.getZ());
        ctx.drawTextWithShadow(client.textRenderer, xyz, x + 9, y + 19, TEXT);
        String block = "BLOCK  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ()
                + "   •   YAW " + Math.round(player.getYaw()) + "°";
        ctx.drawTextWithShadow(client.textRenderer, block, x + 9, y + 31, MUTED);
    }

    private static void drawArrayList(DrawContext ctx, MinecraftClient client, int screenWidth, int accent) {
        List<Module> active = new ArrayList<>();
        for (Module module : ModuleManager.all()) {
            if (module.enabled() && !module.name().equals("Watermark")
                    && !module.name().equals("ArrayList")) active.add(module);
        }
        active.sort(Comparator.comparingInt((Module m) ->
                client.textRenderer.getWidth(m.name())).reversed());
        int y = 8;
        for (Module module : active) {
            String name = module.name();
            int textWidth = client.textRenderer.getWidth(name);
            int right = screenWidth - 8;
            int left = right - textWidth - 20;
            ctx.fill(left, y, right, y + 14, PANEL);
            ctx.fill(left, y, left + 2, y + 14, accent);
            ctx.drawTextWithShadow(client.textRenderer, name, left + 8, y + 3, TEXT);
            y += 17;
        }
    }

    private static void drawPanel(DrawContext ctx, int x, int y, int right, int bottom, int accent) {
        ctx.fill(x - 2, y - 2, right + 2, bottom + 2, 0x403B25A8);
        ctx.fill(x, y, right, bottom, PANEL);
        ctx.fillGradient(x, y, right, y + 1, PURPLE, BLUE);
        ctx.fillGradient(x, bottom - 1, right, bottom, PURPLE, BLUE);
    }

    private static int blend(int a, int b, float t) {
        int ar = (a >>> 16) & 255, ag = (a >>> 8) & 255, ab = a & 255;
        int br = (b >>> 16) & 255, bg = (b >>> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
