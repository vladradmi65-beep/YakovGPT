package com.yakovgpt.client.gui;

import com.yakovgpt.client.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

public final class WatermarkOverlay {
    private static final Identifier LOGO = Identifier.of("yakovgpt", "textures/gui/ygpt_logo.png");
    private static final Identifier LAYER = Identifier.of("yakovgpt", "watermark");
    private static final int PURPLE = 0xFF9B72FF;
    private static final int BLUE = 0xFF51D8F2;

    private WatermarkOverlay() {}

    public static void register() {
        HudLayerRegistrationCallback.EVENT.register(layeredDrawer ->
                layeredDrawer.attachLayerBefore(IdentifiedLayer.CHAT, LAYER, WatermarkOverlay::render));
    }

    private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || !ModuleManager.isEnabled("Watermark")) return;

        long now = System.currentTimeMillis();
        float pulse = (float) ((Math.sin(now / 650.0) + 1.0) * 0.5);
        int accent = blend(PURPLE, BLUE, pulse);
        int x = 10;
        int y = 10;
        int right = x + 204;
        int bottom = y + 53;

        ctx.fill(x - 2, y - 2, right + 2, bottom + 2, 0x503B25A8);
        ctx.fill(x - 1, y - 1, right + 1, bottom + 1, 0x684D36B8);
        ctx.fill(x, y, right, bottom, 0xE90C1020);
        ctx.fillGradient(x, y, right, y + 2, PURPLE, BLUE);
        ctx.drawTexture(RenderLayer::getGuiTextured, LOGO,
                x + 7, y + 11, 0.0F, 0.0F, 82, 32, 256, 100);
        ctx.fill(x + 96, y + 9, x + 97, y + 44, 0xFF34415D);
        ctx.drawTextWithShadow(client.textRenderer, "YAKOVGPT", x + 106, y + 12, 0xFFF1ECFF);
        ctx.drawTextWithShadow(client.textRenderer, "FPS  " + client.getCurrentFps() + "   •   1.21.4",
                x + 106, y + 26, accent);
        ctx.drawTextWithShadow(client.textRenderer, "FABRIC CLIENT", x + 106, y + 39, 0xFF8492B0);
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
