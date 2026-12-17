package com.yakovgpt.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class BrandedTitleScreen extends TitleScreen {
    @Override
    protected void init() {
        super.init();
        addDrawableChild(ButtonWidget.builder(Text.literal("YGPT CHANGELOG"),
                button -> client.setScreen(new ChangelogScreen(this)))
                .dimensions(width - 126, height - 30, 116, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        long time = System.currentTimeMillis();
        int panelWidth = 176;
        int x = 12;
        int y = 12;
        context.fill(x, y, x + panelWidth, y + 42, 0xD90A1020);
        context.fillGradient(x, y, x + panelWidth, y + 2,
                accent(time), accent(time + 1100));
        context.fill(x, y + 40, x + panelWidth, y + 42, 0xFF263650);

        drawMark(context, x + 10, y + 10);
        context.drawTextWithShadow(textRenderer, "YGPT",
                x + 42, y + 8, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "WINTER EDITION",
                x + 43, y + 22, 0xFF8FE9FF);
        context.drawTextWithShadow(textRenderer, "YAKOVGPT CLIENT  /  1.21.4",
                x + 10, y + 48, 0xFFD6E3F8);

        String title = "YGPT";
        int titleWidth = textRenderer.getWidth(title) * 3;
        int titleX = (width - titleWidth) / 2;
        context.drawText(textRenderer, title, titleX, 38, 0x36DCEBFF, false);
        context.drawTextWithShadow(textRenderer, "A WINTER BUILD",
                width / 2 - textRenderer.getWidth("A WINTER BUILD") / 2,
                55, 0xFFB9C8E8);

        // Subtle snow-like pixels stay in the background and do not cover menu controls.
        for (int i = 0; i < 34; i++) {
            int sx = Math.floorMod(i * 137 + (int) (time / (90L + i % 5)), Math.max(1, width));
            int sy = Math.floorMod(i * 71 + (int) (time / (130L + i % 7)), Math.max(1, height));
            context.fill(sx, sy, sx + 2, sy + 2, (i % 3 == 0) ? 0x668FE9FF : 0x44FFFFFF);
        }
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

    private static int accent(long offset) {
        float hue = (System.currentTimeMillis() % 6200L + offset) / 6200.0F;
        return 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, 0.68F, 1.0F) & 0xFFFFFF);
    }
}
