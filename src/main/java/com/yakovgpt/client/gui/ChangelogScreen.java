package com.yakovgpt.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ChangelogScreen extends Screen {
    private final Screen parent;

    public ChangelogScreen(Screen parent) {
        super(Text.literal("YGPT Changelog"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("BACK"),
                button -> client.setScreen(parent))
                .dimensions(width / 2 - 54, height - 34, 108, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelWidth = Math.min(390, width - 32);
        int left = (width - panelWidth) / 2;
        int top = Math.max(18, (height - 250) / 2);
        context.fill(left, top, left + panelWidth, top + 244, 0xEF0A1020);
        context.fillGradient(left, top, left + panelWidth, top + 3,
                0xFF75E7FF, 0xFF9B7BFF);
        context.drawTextWithShadow(textRenderer, "YGPT  /  CHANGELOG",
                left + 16, top + 15, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "WINTER BUILD  •  1.21.4",
                left + 16, top + 31, 0xFF8FE9FF);

        int y = top + 58;
        y = section(context, left + 16, y, "VISUALS",
                "• China Hat: filled rainbow surface and brim",
                "• Trails and HUD visual polish");
        y = section(context, left + 16, y + 9, "INTERFACE",
                "• New YGPT winter watermark",
                "• Branded main menu and animated startup screen",
                "• Dedicated changelog page");
        section(context, left + 16, y + 9, "CLIENT",
                "• Fabric 1.21.4",
                "• DropDown ClickGUI and configurable modules");

        super.render(context, mouseX, mouseY, delta);
    }

    private int section(DrawContext context, int x, int y, String title, String... lines) {
        context.drawTextWithShadow(textRenderer, title, x, y, 0xFF9BBDFF);
        y += 14;
        for (String line : lines) {
            context.drawTextWithShadow(textRenderer, line, x + 5, y, 0xFFE0E8F8);
            y += 13;
        }
        return y;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
