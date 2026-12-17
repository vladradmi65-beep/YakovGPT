package com.yakovgpt.client.gui;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.ModuleManager;
import com.yakovgpt.client.module.setting.BooleanSetting;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;
import com.yakovgpt.client.module.setting.Setting;
import com.yakovgpt.client.module.setting.StringSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 148;
    private static final int HEADER_H = 32;
    private static final int ROW_H = 24;
    private static final int SETTING_H = 24;
    private static final int GAP = 9;

    private static final int ACCENT_A = 0xFF9B6BFF;
    private static final int ACCENT_B = 0xFF54D6FF;
    private static final int PANEL = 0xF20D1220;
    private static final int PANEL_HEADER = 0xF51A2134;

    private final Map<Module, Boolean> expanded = new HashMap<>();
    private Module binding;
    private StringSetting editingString;
    private long openedAt;

    public ClickGuiScreen() {
        super(Text.literal("YakovGPT • DropDown"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long elapsed = System.currentTimeMillis() - openedAt;
        int accent = animatedAccent(elapsed);

        ctx.fill(0, 0, width, height, 0xD9090D17);

        int totalWidth = Category.values().length * PANEL_W
                + (Category.values().length - 1) * GAP;
        int startX = Math.max(12, (width - totalWidth) / 2);
        int top = Math.max(43, (height - tallestPanelHeight()) / 2);

        int index = 0;
        for (Category category : Category.values()) {
            int x = startX + index++ * (PANEL_W + GAP);
            drawPanel(ctx, category, x, top, mouseX, mouseY, accent, elapsed);
        }

        drawBrandMark(ctx, 14, 9, accent);
        ctx.drawTextWithShadow(textRenderer, "YGPT", 42, 11, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "WINTER EDITION  /  FABRIC  /  1.21.4",
                82, 14, 0xFF9AA6C4);
        ctx.drawTextWithShadow(textRenderer, "RSHIFT  CLOSE",
                width - 106, 14, 0xFF8B98B7);

        if (binding != null) {
            ctx.fill(0, 0, width, height, 0xB9050913);
            String prompt = "PRESS A KEY OR MOUSE BUTTON  •  ESC TO CANCEL  •  " + binding.name();
            int textWidth = textRenderer.getWidth(prompt);
            ctx.drawTextWithShadow(textRenderer, prompt,
                    (width - textWidth) / 2, height / 2, 0xFFFFFFFF);
        } else if (editingString != null) {
            ctx.fill(0, height - 34, width, height, 0xD9050913);
            String prompt = "EDIT " + editingString.name() + ": " + editingString.value()
                    + "  •  ENTER SAVE  •  ESC CANCEL";
            int textWidth = textRenderer.getWidth(prompt);
            ctx.drawTextWithShadow(textRenderer, prompt,
                    Math.max(8, (width - textWidth) / 2), height - 22, 0xFF8FD7FF);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawPanel(DrawContext ctx, Category category, int x, int y,
                           int mouseX, int mouseY, int accent, long elapsed) {
        var modules = ModuleManager.byCategory(category);
        int panelHeight = panelHeight(category);

        ctx.fill(x, y, x + PANEL_W, y + panelHeight, 0xF00D1321);
        ctx.fillGradient(x, y, x + PANEL_W, y + 3, accent, ACCENT_B);
        ctx.fill(x, y + 3, x + PANEL_W, y + HEADER_H, PANEL_HEADER);

        int shine = (int) ((elapsed / 10L) % (PANEL_W + 34)) - 17;
        ctx.fill(x + shine, y + 3, x + shine + 18, y + 5, 0x28FFFFFF);

        int active = (int) modules.stream().filter(Module::enabled).count();
        ctx.drawTextWithShadow(textRenderer, category.title().toUpperCase(),
                x + 10, y + 11, 0xFFF1F4FF);
        ctx.drawTextWithShadow(textRenderer, active + "/" + modules.size(),
                x + PANEL_W - 35, y + 11, 0xFF9AA6C4);

        int rowY = y + HEADER_H + 3;
        for (Module module : modules) {
            boolean hover = inside(mouseX, mouseY, x + 4, rowY, x + PANEL_W - 4, rowY + ROW_H);
            if (hover) ctx.fill(x + 4, rowY, x + PANEL_W - 4, rowY + ROW_H - 1, 0xFF202B42);
            if (module.enabled()) {
                ctx.fillGradient(x + 5, rowY + 4, x + 8, rowY + ROW_H - 4, ACCENT_A, ACCENT_B);
            }

            ctx.drawTextWithShadow(textRenderer, module.name(), x + 13, rowY + 8,
                    module.enabled() ? 0xFFFFFFFF : 0xFF9BA7C0);

            String state = module.enabled() ? "ON" : (module.implemented() ? "OFF" : "WIP");
            int stateColor = module.enabled() ? 0xFF75E0C0
                    : (module.implemented() ? 0xFF65718B : 0xFFBD9B67);
            ctx.drawTextWithShadow(textRenderer, state,
                    x + PANEL_W - textRenderer.getWidth(state) - 10, rowY + 8, stateColor);

            rowY += ROW_H;
            if (expanded.getOrDefault(module, false)) {
                for (Setting<?> setting : module.settings()) {
                    drawSetting(ctx, setting, x, rowY, mouseX, mouseY);
                    rowY += SETTING_H;
                }
            }
        }

        ctx.fill(x + 8, y + panelHeight - 2, x + PANEL_W - 8, y + panelHeight - 1, 0x3354D6FF);
    }

    private void drawSetting(DrawContext ctx, Setting<?> setting, int x, int y,
                             int mouseX, int mouseY) {
        boolean hover = inside(mouseX, mouseY, x + 5, y, x + PANEL_W - 5, y + SETTING_H);
        if (hover) ctx.fill(x + 5, y, x + PANEL_W - 5, y + SETTING_H - 1, 0xAA182238);

        if (setting instanceof BooleanSetting bool) {
            ctx.drawTextWithShadow(textRenderer, setting.name(), x + 12, y + 8, 0xFFADB8D0);
            String value = bool.enabled() ? "ON" : "OFF";
            ctx.drawTextWithShadow(textRenderer, value,
                    x + PANEL_W - textRenderer.getWidth(value) - 12, y + 8,
                    bool.enabled() ? 0xFF75E0C0 : 0xFF65718B);
        } else if (setting instanceof ModeSetting mode) {
            ctx.drawTextWithShadow(textRenderer, setting.name(), x + 12, y + 8, 0xFFADB8D0);
            String value = mode.value();
            ctx.drawTextWithShadow(textRenderer, value,
                    x + PANEL_W - textRenderer.getWidth(value) - 12, y + 8, 0xFF8FD7FF);
        } else if (setting instanceof NumberSetting number) {
            String value = String.format(java.util.Locale.ROOT, "%.1f", number.number());
            ctx.drawTextWithShadow(textRenderer, setting.name(), x + 12, y + 2, 0xFFADB8D0);
            ctx.drawTextWithShadow(textRenderer, value,
                    x + PANEL_W - textRenderer.getWidth(value) - 12, y + 2, 0xFF8FD7FF);
            int barX = x + 11;
            int barW = PANEL_W - 22;
            int barY = y + 15;
            ctx.fill(barX, barY, barX + barW, barY + 4, 0xFF303A51);
            int filled = (int) (barW * number.fraction());
            if (filled > 0) ctx.fillGradient(barX, barY, barX + filled, barY + 4, ACCENT_A, ACCENT_B);
            ctx.fill(barX + filled - 1, barY - 1, barX + filled + 1, barY + 5, 0xFFEAF4FF);
        } else if (setting instanceof StringSetting string) {
            ctx.drawTextWithShadow(textRenderer, setting.name(), x + 12, y + 8, 0xFFADB8D0);
            String value = string.value();
            if (value.length() > 9) value = value.substring(0, 9) + "…";
            String suffix = editingString == string ? "EDIT" : value;
            ctx.drawTextWithShadow(textRenderer, suffix,
                    x + PANEL_W - textRenderer.getWidth(suffix) - 12, y + 8, 0xFF8FD7FF);
        }
    }

    private int panelHeight(Category category) {
        int result = HEADER_H + 6;
        for (Module module : ModuleManager.byCategory(category)) {
            result += ROW_H;
            if (expanded.getOrDefault(module, false)) result += module.settings().size() * SETTING_H;
        }
        return result + 4;
    }

    private int tallestPanelHeight() {
        int max = 0;
        for (Category category : Category.values()) max = Math.max(max, panelHeight(category));
        return max;
    }

    private static boolean inside(double mx, double my, int left, int top, int right, int bottom) {
        return mx >= left && mx <= right && my >= top && my < bottom;
    }

    private int panelTop() {
        return Math.max(43, (height - tallestPanelHeight()) / 2);
    }

    private int panelStartX() {
        int totalWidth = Category.values().length * PANEL_W
                + (Category.values().length - 1) * GAP;
        return Math.max(12, (width - totalWidth) / 2);
    }

    private void interactWithSetting(Setting<?> setting, int x, double mouseX, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (setting instanceof BooleanSetting bool) {
                bool.toggle();
            } else if (setting instanceof ModeSetting mode) {
                mode.next();
            } else if (setting instanceof NumberSetting number) {
                double fraction = (mouseX - (x + 11.0)) / (PANEL_W - 22.0);
                number.setFromFraction(fraction);
            } else if (setting instanceof StringSetting string) {
                editingString = string;
            }
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            if (setting instanceof ModeSetting mode) {
                mode.previous();
            } else if (setting instanceof NumberSetting number) {
                number.reset();
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (binding != null) {
            binding.setKey(-100 - button);
            binding = null;
            return true;
        }

        int startX = panelStartX();
        int top = panelTop();
        int index = 0;

        for (Category category : Category.values()) {
            int x = startX + index++ * (PANEL_W + GAP);
            if (mouseX < x || mouseX > x + PANEL_W) continue;

            int rowY = top + HEADER_H + 3;
            for (Module module : ModuleManager.byCategory(category)) {
                if (inside(mouseX, mouseY, x + 4, rowY, x + PANEL_W - 4, rowY + ROW_H)) {
                    editingString = null;
                    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && module.implemented()) module.toggle();
                    else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) expanded.put(module, !expanded.getOrDefault(module, false));
                    else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) binding = module;
                    return true;
                }

                rowY += ROW_H;
                if (expanded.getOrDefault(module, false)) {
                    for (Setting<?> setting : module.settings()) {
                        if (inside(mouseX, mouseY, x + 5, rowY, x + PANEL_W - 5, rowY + SETTING_H)) {
                            interactWithSetting(setting, x, mouseX, button);
                            return true;
                        }
                        rowY += SETTING_H;
                    }
                }
            }
        }

        editingString = null;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE) binding.setKey(keyCode);
            binding = null;
            return true;
        }

        if (editingString != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER
                    || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                editingString = null;
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                editingString.backspace();
            }
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (editingString != null) {
            if (!Character.isISOControl(chr) && editingString.value().length() < 96) {
                editingString.append(chr);
            }
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void drawBrandMark(DrawContext ctx, int x, int y, int accent) {
        ctx.fill(x, y, x + 22, y + 22, 0xFF111B2D);
        ctx.fillGradient(x, y, x + 22, y + 2, accent, ACCENT_B);
        ctx.fill(x + 4, y + 4, x + 18, y + 6, 0xFF54D6FF);
        ctx.fill(x + 4, y + 6, x + 7, y + 17, 0xFF9B6BFF);
        ctx.fill(x + 7, y + 15, x + 18, y + 18, 0xFF9B6BFF);
        ctx.fill(x + 15, y + 7, x + 18, y + 15, 0xFF54D6FF);
    }

    private static int animatedAccent(long elapsed) {
        double pulse = (Math.sin(elapsed / 700.0) + 1.0) * 0.5;
        return blend(ACCENT_A, ACCENT_B, pulse);
    }

    private static int blend(int first, int second, double amount) {
        int a = (first >>> 24) & 0xFF;
        int r = (int) (((first >>> 16) & 0xFF) * (1.0 - amount)
                + ((second >>> 16) & 0xFF) * amount);
        int g = (int) (((first >>> 8) & 0xFF) * (1.0 - amount)
                + ((second >>> 8) & 0xFF) * amount);
        int b = (int) ((first & 0xFF) * (1.0 - amount) + (second & 0xFF) * amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
