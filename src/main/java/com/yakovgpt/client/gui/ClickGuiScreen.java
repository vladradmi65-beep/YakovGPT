package com.yakovgpt.client.gui;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 142;
    private static final int HEADER_H = 30;
    private static final int ROW_H = 23;
    private static final int GAP = 9;
    private static final int ACCENT_A = 0xFF9B6BFF;
    private static final int ACCENT_B = 0xFF54D6FF;
    private final Map<Category, Integer> scroll = new EnumMap<>(Category.class);
    private final Map<Module, Boolean> expanded = new HashMap<>();
    private Module binding;
    private long openedAt;

    public ClickGuiScreen() {
        super(Text.literal("YakovGPT • ClickGUI"));
        for (Category c : Category.values()) scroll.put(c, 0);
    }

    @Override protected void init() { openedAt = System.currentTimeMillis(); }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Deliberately no full-screen blur: panels stay crisp and readable in combat.
        ctx.fill(0, 0, width, height, 0x66060912);
        int total = Category.values().length * PANEL_W + (Category.values().length - 1) * GAP;
        int startX = Math.max(12, (width - total) / 2);
        int top = Math.max(35, (height - 330) / 2);
        int index = 0;
        for (Category category : Category.values()) {
            int x = startX + index++ * (PANEL_W + GAP);
            drawPanel(ctx, category, x, top, mouseX, mouseY);
        }
        ctx.drawTextWithShadow(textRenderer, "YakovGPT", 14, 12, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "1.21.4  •  DROP-DOWN", 94, 13, 0xFF9AA6C4);
        if (binding != null) {
            ctx.fill(0, 0, width, height, 0x99050913);
            String prompt = "Press a key or MMB to bind " + binding.name() + "  •  ESC to cancel";
            int tw = textRenderer.getWidth(prompt);
            ctx.drawTextWithShadow(textRenderer, prompt, (width - tw) / 2, height / 2, 0xFFFFFFFF);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawPanel(DrawContext ctx, Category category, int x, int y, int mx, int my) {
        var modules = ModuleManager.byCategory(category);
        int h = HEADER_H + Math.min(modules.size(), 12) * ROW_H + 8;
        ctx.fill(x - 1, y - 1, x + PANEL_W + 1, y + h + 1, 0x553B4B70);
        ctx.fill(x, y, x + PANEL_W, y + h, 0xF20D1220);
        ctx.fillGradient(x, y, x + PANEL_W, y + 2, ACCENT_A, ACCENT_B);
        ctx.fill(x, y + 2, x + PANEL_W, y + HEADER_H, 0xF51A2134);
        ctx.drawTextWithShadow(textRenderer, category.title(), x + 10, y + 10, 0xFFF1F4FF);
        ctx.drawTextWithShadow(textRenderer, String.format("%02d", modules.size()), x + PANEL_W - 23, y + 10, 0xFF8794B5);

        int rowY = y + HEADER_H + 3;
        int offset = scroll.get(category);
        int shown = 0;
        for (int i = offset; i < modules.size() && shown < 12; i++, shown++) {
            Module module = modules.get(i);
            boolean hover = mx >= x + 4 && mx <= x + PANEL_W - 4 && my >= rowY && my < rowY + ROW_H;
            if (hover) ctx.fill(x + 4, rowY, x + PANEL_W - 4, rowY + ROW_H - 1, 0xFF202B42);
            if (module.enabled()) {
                ctx.fill(x + 4, rowY + 3, x + 6, rowY + ROW_H - 4, ACCENT_A);
            }
            ctx.drawTextWithShadow(textRenderer, module.name(), x + 11, rowY + 7,
                    module.enabled() ? 0xFFFFFFFF : 0xFF9BA7C0);
            String state = module.enabled() ? "ON" : "OFF";
            int color = module.enabled() ? 0xFF75E0C0 : 0xFF65718B;
            ctx.drawTextWithShadow(textRenderer, state, x + PANEL_W - 28, rowY + 7, color);
            rowY += ROW_H;
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (binding != null) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
                binding.setKey(-100 - button);
                binding = null;
            }
            return true;
        }
        int total = Category.values().length * PANEL_W + (Category.values().length - 1) * GAP;
        int startX = Math.max(12, (width - total) / 2);
        int top = Math.max(35, (height - 330) / 2);
        int index = 0;
        for (Category category : Category.values()) {
            int x = startX + index++ * (PANEL_W + GAP);
            int rowY = top + HEADER_H + 3;
            int offset = scroll.get(category);
            var modules = ModuleManager.byCategory(category);
            for (int i = offset; i < modules.size() && i < offset + 12; i++) {
                Module module = modules.get(i);
                if (mouseX >= x + 4 && mouseX <= x + PANEL_W - 4 &&
                    mouseY >= rowY && mouseY < rowY + ROW_H) {
                    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) module.toggle();
                    else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) expanded.put(module, !expanded.getOrDefault(module, false));
                    else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) binding = module;
                    return true;
                }
                rowY += ROW_H;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) binding = null;
            else binding.setKey(keyCode);
            binding = null;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean shouldPause() { return false; }
}
