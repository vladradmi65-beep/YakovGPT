package com.yakovgpt.client.gui;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 148;
    private static final int HEADER_H = 38;
    private static final int ROW_H = 27;
    private static final int GAP = 9;
    private static final int PURPLE = 0xFF9B72FF;
    private static final int BLUE = 0xFF51D8F2;
    private static final int TEXT = 0xFFF1F4FF;
    private static final int MUTED = 0xFF8290AC;
    private static final Identifier LOGO = Identifier.of("yakovgpt", "textures/gui/ygpt_logo.png");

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

    private float wave() {
        return (float) ((Math.sin(System.currentTimeMillis() / 520.0) + 1.0) * 0.5);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float pulse = wave();
        int accent = blend(PURPLE, BLUE, pulse);
        ctx.fill(0, 0, width, height, 0xB9070B14);
        drawBackdrop(ctx, pulse);
        drawTopBar(ctx, accent);

        int total = Category.values().length * PANEL_W + (Category.values().length - 1) * GAP;
        int startX = Math.max(8, (width - total) / 2);
        int top = 66;
        int panelBottom = Math.max(top + 120, height - 43);

        int index = 0;
        for (Category category : Category.values()) {
            drawPanel(ctx, category, startX + index++ * (PANEL_W + GAP), top,
                    panelBottom, mouseX, mouseY, accent, pulse);
        }
        drawFooter(ctx, accent);

        if (binding != null) {
            ctx.fill(0, 0, width, height, 0xC9080B14);
            int boxW = 270;
            int x = (width - boxW) / 2;
            int y = height / 2 - 35;
            glow(ctx, x, y, x + boxW, y + 70, accent);
            ctx.fill(x, y, x + boxW, y + 70, 0xFF151C2C);
            ctx.fillGradient(x, y, x + boxW, y + 2, PURPLE, BLUE);
            ctx.drawCenteredTextWithShadow(textRenderer, "ASSIGN KEY", width / 2, y + 13, TEXT);
            ctx.drawCenteredTextWithShadow(textRenderer, binding.name() + "  •  PRESS ANY KEY / MMB",
                    width / 2, y + 31, 0xFFB7C2DA);
            ctx.drawCenteredTextWithShadow(textRenderer, "ESC  CANCEL", width / 2, y + 51, MUTED);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawBackdrop(DrawContext ctx, float pulse) {
        int x = width / 2;
        int y = height / 2;
        int c1 = blend(0x332F1B59, 0x33205268, pulse);
        ctx.fillGradient(0, 0, width, height, 0xFF080B13, 0xFF0C1220);
        ctx.fill(x - 280, y - 210, x + 280, y + 210, c1);
        long now = System.currentTimeMillis();
        for (int i = 0; i < 34; i++) {
            int sx = Math.floorMod(i * 113 + 37, Math.max(1, width));
            int sy = Math.floorMod(i * 67 + 23, Math.max(1, height));
            int alpha = 35 + (int) (75 * (0.5 + 0.5 * Math.sin(now / 500.0 + i)));
            ctx.fill(sx, sy, sx + 2, sy + 2, (alpha << 24) | 0x00BCA8FF);
        }
        ctx.fillGradient(0, 0, width, 1, PURPLE, BLUE);
    }

    private void drawTopBar(DrawContext ctx, int accent) {
        int x = Math.max(12, (width - 440) / 2);
        int right = x + 440;
        glow(ctx, x, 8, right, 54, accent);
        ctx.fill(x, 8, right, 54, 0xF0141B2B);
        ctx.fillGradient(x, 8, right, 10, PURPLE, BLUE);
        ctx.drawTexture(RenderLayer::getGuiTextured, LOGO,
                x + 12, 15, 0.0F, 0.0F, 84, 33, 256, 100);
        ctx.fill(x + 105, 15, x + 106, 43, 0xFF35415B);
        ctx.drawTextWithShadow(textRenderer, "YAKOVGPT CLIENT", x + 117, 17, TEXT);
        ctx.drawTextWithShadow(textRenderer, "NEON DROP-DOWN  /  1.21.4", x + 117, 31, MUTED);
        String rightText = "FABRIC  •  READY";
        ctx.drawTextWithShadow(textRenderer, rightText,
                right - textRenderer.getWidth(rightText) - 13, 25, accent);
    }

    private void drawPanel(DrawContext ctx, Category category, int x, int top, int bottom,
                           int mx, int my, int accent, float pulse) {
        int panelH = bottom - top;
        glow(ctx, x - 2, top - 2, x + PANEL_W + 2, bottom + 2, blend(PURPLE, BLUE, pulse));
        ctx.fill(x, top, x + PANEL_W, bottom, 0xF20D1422);
        ctx.fillGradient(x, top, x + PANEL_W, top + 3, PURPLE, BLUE);
        ctx.fill(x, top + 3, x + PANEL_W, top + HEADER_H, 0xFF182237);
        ctx.drawTextWithShadow(textRenderer, category.title().toUpperCase(), x + 11, top + 12, TEXT);
        var modules = ModuleManager.byCategory(category);
        String count = String.format("%02d", modules.size());
        ctx.drawTextWithShadow(textRenderer, count, x + PANEL_W - 27, top + 12, accent);
        ctx.fill(x + 10, top + HEADER_H - 1, x + PANEL_W - 10, top + HEADER_H,
                0xFF29354C);

        int rowY = top + HEADER_H + 5;
        int first = Math.min(scroll.get(category), Math.max(0, modules.size() - 1));
        for (int i = first; i < modules.size(); i++) {
            Module module = modules.get(i);
            int rowHeight = ROW_H + (expanded.getOrDefault(module, false) ? 36 : 0);
            if (rowY + rowHeight > bottom - 8) break;

            boolean hover = mx >= x + 5 && mx <= x + PANEL_W - 5
                    && my >= rowY && my < rowY + ROW_H;
            if (hover) ctx.fill(x + 5, rowY, x + PANEL_W - 5, rowY + ROW_H - 1, 0xFF25324A);
            if (module.enabled()) {
                ctx.fillGradient(x + 6, rowY + 5, x + 8, rowY + ROW_H - 5, PURPLE, BLUE);
                ctx.fill(x + 12, rowY + 4, x + 13, rowY + ROW_H - 4, 0xFF55D8F2);
            }
            ctx.drawTextWithShadow(textRenderer, trim(module.name(), PANEL_W - 53),
                    x + 18, rowY + 9, module.enabled() ? TEXT : 0xFFA0ABC1);
            int sx = x + PANEL_W - 25;
            int sy = rowY + 9;
            ctx.fill(sx, sy, sx + 13, sy + 8, module.enabled() ? 0xFF7258B9 : 0xFF354158);
            ctx.fill(module.enabled() ? sx + 7 : sx + 1, sy + 1,
                    module.enabled() ? sx + 12 : sx + 6, sy + 7,
                    module.enabled() ? 0xFFEDE8FF : 0xFF9BA7BC);
            rowY += ROW_H;

            if (expanded.getOrDefault(module, false)) {
                ctx.fill(x + 6, rowY, x + PANEL_W - 6, rowY + 35, 0xFF111A29);
                drawDescription(ctx, module.description(), x + 11, rowY + 4, PANEL_W - 22);
                String bind = "BIND  " + keyName(module.key());
                ctx.drawTextWithShadow(textRenderer, bind, x + 11, rowY + 24, accent);
                rowY += 36;
            }
        }

        if (modules.size() > 1) {
            int max = Math.max(0, modules.size() - 1);
            String hint = "SCROLL  " + (scroll.get(category) + 1) + "/" + modules.size();
            ctx.drawCenteredTextWithShadow(textRenderer, hint, x + PANEL_W / 2,
                    bottom - 14, MUTED);
        }
    }

    private void drawDescription(DrawContext ctx, String value, int x, int y, int maxWidth) {
        String line = "";
        int lineY = y;
        for (String word : value.split(" ")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (textRenderer.getWidth(next) > maxWidth) {
                if (!line.isEmpty()) ctx.drawText(textRenderer, line, x, lineY, MUTED, false);
                line = word;
                lineY += 9;
                if (lineY > y + 12) break;
            } else line = next;
        }
        if (!line.isEmpty() && lineY <= y + 12) ctx.drawText(textRenderer, line, x, lineY, MUTED, false);
    }

    private void drawFooter(DrawContext ctx, int accent) {
        String hint = "LMB  TOGGLE     RMB  DETAILS     MMB  BIND     RIGHT SHIFT  CLOSE";
        int w = textRenderer.getWidth(hint) + 26;
        int x = (width - w) / 2;
        ctx.fill(x, height - 30, x + w, height - 8, 0xE9141B2B);
        ctx.fillGradient(x, height - 30, x + w, height - 29, PURPLE, BLUE);
        ctx.drawCenteredTextWithShadow(textRenderer, hint, width / 2, height - 22, accent);
    }

    private void glow(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        ctx.fill(x1 - 2, y1 - 2, x2 + 2, y2 + 2, (color & 0x00FFFFFF) | 0x26000000);
        ctx.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, (color & 0x00FFFFFF) | 0x36000000);
    }

    private int blend(int a, int b, float t) {
        int aa = (a >>> 24) & 255, ar = (a >>> 16) & 255, ag = (a >>> 8) & 255, ab = a & 255;
        int br = (b >>> 16) & 255, bg = (b >>> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return (aa << 24) | (r << 16) | (g << 8) | bl;
    }

    private String trim(String value, int maxWidth) {
        if (textRenderer.getWidth(value) <= maxWidth) return value;
        String result = value;
        while (!result.isEmpty() && textRenderer.getWidth(result + "...") > maxWidth)
            result = result.substring(0, result.length() - 1);
        return result + "...";
    }

    private String keyName(int key) {
        if (key == 0) return "NONE";
        if (key == -102) return "MMB";
        String name = GLFW.glfwGetKeyName(key, 0);
        return name == null ? "KEY " + key : name.toUpperCase();
    }

    private int[] panelPosition(Category category) {
        int total = Category.values().length * PANEL_W + (Category.values().length - 1) * GAP;
        int startX = Math.max(8, (width - total) / 2);
        int index = category.ordinal();
        return new int[]{startX + index * (PANEL_W + GAP), 66, Math.max(177, height - 43)};
    }

    private Module moduleAt(Category category, double mx, double my) {
        int[] p = panelPosition(category);
        int rowY = p[1] + HEADER_H + 5;
        var modules = ModuleManager.byCategory(category);
        int first = Math.min(scroll.get(category), Math.max(0, modules.size() - 1));
        for (int i = first; i < modules.size(); i++) {
            Module module = modules.get(i);
            int rowHeight = ROW_H + (expanded.getOrDefault(module, false) ? 36 : 0);
            if (rowY + rowHeight > p[2] - 8) break;
            if (mx >= p[0] + 5 && mx <= p[0] + PANEL_W - 5 && my >= rowY && my < rowY + ROW_H)
                return module;
            rowY += rowHeight;
        }
        return null;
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
        for (Category category : Category.values()) {
            Module module = moduleAt(category, mouseX, mouseY);
            if (module == null) continue;
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) module.toggle();
            else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT)
                expanded.put(module, !expanded.getOrDefault(module, false));
            else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) binding = module;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        for (Category category : Category.values()) {
            int[] p = panelPosition(category);
            if (mouseX >= p[0] && mouseX <= p[0] + PANEL_W && mouseY >= p[1] && mouseY <= p[2]) {
                int max = Math.max(0, ModuleManager.byCategory(category).size() - 1);
                scroll.put(category, Math.max(0, Math.min(max,
                        scroll.get(category) - (int) Math.signum(verticalAmount))));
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
