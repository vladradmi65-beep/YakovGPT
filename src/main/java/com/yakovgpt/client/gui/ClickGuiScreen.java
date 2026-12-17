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
    private static final int PANEL_W = 146;
    private static final int HEADER_H = 34;
    private static final int ROW_H = 25;
    private static final int GAP = 8;
    private static final int ACCENT_A = 0xFF9A6BFF;
    private static final int ACCENT_B = 0xFF55D8F2;

    private final Map<Category, Integer> scroll = new EnumMap<>(Category.class);
    private final Map<Module, Boolean> expanded = new HashMap<>();
    private Module binding;
    private long openedAt;

    public ClickGuiScreen() {
        super(Text.literal("YakovGPT • DropDown"));
        for (Category category : Category.values()) scroll.put(category, 0);
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - openedAt;
        float fade = Math.min(1.0f, elapsed / 180.0f);
        ctx.fill(0, 0, width, height, 0xA8070A12);

        int count = Category.values().length;
        int total = count * PANEL_W + (count - 1) * GAP;
        int startX = Math.max(8, (width - total) / 2);
        int top = Math.max(42, (height - 360) / 2);

        drawTopBar(ctx);
        int index = 0;
        for (Category category : Category.values()) {
            int x = startX + index++ * (PANEL_W + GAP);
            drawPanel(ctx, category, x, top, mouseX, mouseY, fade);
        }
        drawFooter(ctx);

        if (binding != null) {
            ctx.fill(0, 0, width, height, 0xB8070A12);
            String prompt = "PRESS A KEY OR MMB  •  " + binding.name();
            int tw = textRenderer.getWidth(prompt);
            int boxW = tw + 34;
            int x = (width - boxW) / 2;
            int y = height / 2 - 19;
            ctx.fill(x, y, x + boxW, y + 42, 0xFF171D2D);
            ctx.fillGradient(x, y, x + boxW, y + 2, ACCENT_A, ACCENT_B);
            ctx.drawCenteredTextWithShadow(textRenderer, prompt, width / 2, y + 10, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, "ESC TO CANCEL", width / 2, y + 25, 0xFF8995B0);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawTopBar(DrawContext ctx) {
        ctx.fill(12, 10, 174, 35, 0xE9161D2D);
        ctx.fill(12, 10, 14, 35, ACCENT_A);
        ctx.drawTextWithShadow(textRenderer, "YGPT", 22, 15, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "DROP-DOWN", 61, 16, 0xFF9AA8C5);
        String version = "1.21.4  •  RIGHT SHIFT";
        ctx.drawTextWithShadow(textRenderer, version, width - textRenderer.getWidth(version) - 14, 17, 0xFF8995B0);
    }

    private void drawPanel(DrawContext ctx, Category category, int x, int y, int mx, int my, float fade) {
        var modules = ModuleManager.byCategory(category);
        int visible = Math.min(12, Math.max(5, modules.size()));
        int panelH = HEADER_H + visible * ROW_H + 8;
        ctx.fill(x - 1, y - 1, x + PANEL_W + 1, y + panelH + 1, 0x663C4C70);
        ctx.fill(x, y, x + PANEL_W, y + panelH, 0xF20D1220);
        ctx.fillGradient(x, y, x + PANEL_W, y + 2, ACCENT_A, ACCENT_B);
        ctx.fill(x, y + 2, x + PANEL_W, y + HEADER_H, 0xFF171E30);
        ctx.drawTextWithShadow(textRenderer, category.title().toUpperCase(), x + 10, y + 12, 0xFFF1F4FF);
        String count = String.format("%02d", modules.size());
        ctx.drawTextWithShadow(textRenderer, count, x + PANEL_W - 25, y + 12, 0xFF8491AE);

        int first = scroll.get(category);
        int rowY = y + HEADER_H + 3;
        int shown = 0;
        for (int i = first; i < modules.size() && shown < visible; i++, shown++) {
            Module module = modules.get(i);
            boolean hover = mx >= x + 4 && mx <= x + PANEL_W - 4 && my >= rowY && my < rowY + ROW_H;
            if (hover) ctx.fill(x + 4, rowY, x + PANEL_W - 4, rowY + ROW_H - 1, 0xFF202B42);
            if (module.enabled()) {
                ctx.fillGradient(x + 4, rowY + 4, x + 6, rowY + ROW_H - 4, ACCENT_A, ACCENT_B);
                ctx.fill(x + 9, rowY + 4, x + 10, rowY + ROW_H - 4, 0xFF55D8F2);
            }
            String name = trim(module.name(), PANEL_W - 48);
            ctx.drawTextWithShadow(textRenderer, name, x + 14, rowY + 8,
                    module.enabled() ? 0xFFF5F7FF : 0xFF9AA6BF);
            int dot = module.enabled() ? 0xFF70E0C0 : 0xFF48536B;
            ctx.fill(x + PANEL_W - 17, rowY + 9, x + PANEL_W - 10, rowY + 16, dot);
            rowY += ROW_H;

            if (expanded.getOrDefault(module, false)) {
                ctx.fill(x + 5, rowY - 1, x + PANEL_W - 5, rowY + 34, 0xFF111827);
                drawWrapped(ctx, trim(module.description(), PANEL_W - 20), x + 10, rowY + 3, PANEL_W - 20, 0xFF8996B2);
                String bind = "BIND: " + keyName(module.key()) + "  •  MMB";
                ctx.drawTextWithShadow(textRenderer, bind, x + 10, rowY + 19, 0xFFB7A2FF);
                rowY += 35;
            }
        }
        if (modules.size() > visible) {
            String hint = "SCROLL TO VIEW MORE";
            ctx.drawCenteredTextWithShadow(textRenderer, hint, x + PANEL_W / 2, y + panelH - 11, 0xFF64718C);
        }
    }

    private void drawWrapped(DrawContext ctx, String value, int x, int y, int maxWidth, int color) {
        String line = "";
        int lineY = y;
        for (String word : value.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (textRenderer.getWidth(next) > maxWidth) {
                if (!line.isEmpty()) ctx.drawText(textRenderer, line, x, lineY, color, false);
                line = word;
                lineY += 9;
                if (lineY > y + 14) break;
            } else line = next;
        }
        if (!line.isEmpty() && lineY <= y + 14) ctx.drawText(textRenderer, line, x, lineY, color, false);
    }

    private void drawFooter(DrawContext ctx) {
        String footer = "LMB  ENABLE  •  RMB  SETTINGS  •  MMB  BIND";
        ctx.drawCenteredTextWithShadow(textRenderer, footer, width / 2, height - 17, 0xFF8491AE);
    }

    private String trim(String value, int maxWidth) {
        if (textRenderer.getWidth(value) <= maxWidth) return value;
        String result = value;
        while (!result.isEmpty() && textRenderer.getWidth(result + "...") > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result + "...";
    }

    private String keyName(int key) {
        if (key == 0) return "-";
        if (key == -102) return "MMB";
        String name = GLFW.glfwGetKeyName(key, 0);
        return name == null ? "KEY " + key : name.toUpperCase();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (binding != null) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
                binding.setKey(-102);
                binding = null;
            }
            return true;
        }
        int total = Category.values().length * PANEL_W + (Category.values().length - 1) * GAP;
        int startX = Math.max(8, (width - total) / 2);
        int top = Math.max(42, (height - 360) / 2);
        int index = 0;
        for (Category category : Category.values()) {
            int x = startX + index++ * (PANEL_W + GAP);
            int rowY = top + HEADER_H + 3;
            int first = scroll.get(category);
            int shown = 0;
            for (int i = first; i < ModuleManager.byCategory(category).size() && shown < 12; i++, shown++) {
                Module module = ModuleManager.byCategory(category).get(i);
                if (mouseX >= x + 4 && mouseX <= x + PANEL_W - 4 && mouseY >= rowY && mouseY < rowY + ROW_H) {
                    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) module.toggle();
                    else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) expanded.put(module, !expanded.getOrDefault(module, false));
                    else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) binding = module;
                    return true;
                }
                rowY += ROW_H;
                if (expanded.getOrDefault(module, false)) rowY += 35;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int total = Category.values().length * PANEL_W + (Category.values().length - 1) * GAP;
        int startX = Math.max(8, (width - total) / 2);
        int top = Math.max(42, (height - 360) / 2);
        int index = 0;
        for (Category category : Category.values()) {
            int x = startX + index++ * (PANEL_W + GAP);
            if (mouseX >= x && mouseX <= x + PANEL_W && mouseY >= top && mouseY <= height - 20) {
                int max = Math.max(0, ModuleManager.byCategory(category).size() - 12);
                scroll.put(category, Math.max(0, Math.min(max, scroll.get(category) - (int) Math.signum(verticalAmount))));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE) binding.setKey(keyCode);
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
