package com.yakovgpt.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class StartupScreen extends Screen {
    private final long startedAt = System.currentTimeMillis();
    private static final long DURATION = 2600L;

    public StartupScreen() {
        super(Text.literal("YGPT Loading"));
    }

    public boolean isFinished() {
        return System.currentTimeMillis() - startedAt >= DURATION;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long elapsed = Math.max(0L, System.currentTimeMillis() - startedAt);
        float progress = Math.min(1.0F, elapsed / (float) DURATION);
        int panelWidth = Math.min(330, width - 36);
        int left = (width - panelWidth) / 2;
        int top = height / 2 - 52;

        context.fill(0, 0, width, height, 0xFF080D19);
        for (int i = 0; i < 44; i++) {
            int sx = Math.floorMod(i * 113 + (int) (elapsed / (70L + i % 6)), Math.max(1, width));
            int sy = Math.floorMod(i * 67 + (int) (elapsed / (110L + i % 8)), Math.max(1, height));
            context.fill(sx, sy, sx + 2, sy + 2, i % 2 == 0 ? 0x558FE9FF : 0x44FFFFFF);
        }

        context.fill(left, top, left + panelWidth, top + 112, 0xED10192A);
        context.fillGradient(left, top, left + panelWidth, top + 2,
                0xFF75E7FF, 0xFF9B7BFF);
        drawMark(context, left + panelWidth / 2 - 11, top + 13);
        centered(context, "YGPT", top + 43, 0xFFFFFFFF);
        centered(context, "INITIALIZING WINTER BUILD", top + 59, 0xFF8FE9FF);

        int barX = left + 22;
        int barY = top + 83;
        int barWidth = panelWidth - 44;
        context.fill(barX, barY, barX + barWidth, barY + 5, 0xFF29364D);
        int filled = (int) (barWidth * progress);
        if (filled > 0) context.fillGradient(barX, barY, barX + filled, barY + 5,
                0xFF75E7FF, 0xFF9B7BFF);
        String status = progress < 0.35F ? "Loading interface..."
                : progress < 0.72F ? "Preparing visual modules..."
                : progress < 1.0F ? "Almost ready..." : "Ready";
        centered(context, status, top + 96, 0xFFB7C7E5);
    }

    private void centered(DrawContext context, String value, int y, int color) {
        context.drawTextWithShadow(textRenderer, value,
                width / 2 - textRenderer.getWidth(value) / 2, y, color);
    }

    private static void drawMark(DrawContext context, int x, int y) {
        context.fill(x + 9, y, x + 13, y + 22, 0xFF75E7FF);
        context.fill(x, y + 9, x + 22, y + 13, 0xFF9B7BFF);
        context.fill(x + 3, y + 3, x + 7, y + 7, 0xFFEAFBFF);
        context.fill(x + 15, y + 3, x + 19, y + 7, 0xFFEAFBFF);
        context.fill(x + 3, y + 15, x + 7, y + 19, 0xFFEAFBFF);
        context.fill(x + 15, y + 15, x + 19, y + 19, 0xFFEAFBFF);
        context.fill(x + 10, y + 5, x + 12, y + 17, 0xFFFFFFFF);
        context.fill(x + 5, y + 10, x + 17, y + 12, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
