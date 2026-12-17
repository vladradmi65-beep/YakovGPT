package com.yakovgpt.client.hud;

import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.ModuleManager;
import com.yakovgpt.client.module.impl.CpsCounterModule;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;

import java.nio.DoubleBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class HudRenderer {
    private record Point(int x, int y) {}
    private record Bounds(String id, int x, int y, int width, int height) {}

    private static final long SESSION_STARTED = System.currentTimeMillis();
    private static final Map<String, Point> POSITIONS = new HashMap<>();
    private static final List<Bounds> LAST_BOUNDS = new ArrayList<>();
    private static String dragging;
    private static int dragOffsetX;
    private static int dragOffsetY;
    private static boolean leftWasDown;

    private HudRenderer() {}

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
    }

    public static void tick(MinecraftClient client) {
        boolean chatOpen = client.currentScreen instanceof ChatScreen;
        if (client.getWindow() == null) return;

        long handle = client.getWindow().getHandle();
        boolean leftDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (!chatOpen) {
            dragging = null;
            leftWasDown = leftDown;
            return;
        }

        double mouseX;
        double mouseY;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            DoubleBuffer xBuffer = stack.mallocDouble(1);
            DoubleBuffer yBuffer = stack.mallocDouble(1);
            GLFW.glfwGetCursorPos(handle, xBuffer, yBuffer);
            mouseX = xBuffer.get(0) * client.getWindow().getScaledWidth() / client.getWindow().getWidth();
            mouseY = yBuffer.get(0) * client.getWindow().getScaledHeight() / client.getWindow().getHeight();
        }

        if (leftDown && !leftWasDown) {
            for (int i = LAST_BOUNDS.size() - 1; i >= 0; i--) {
                Bounds bounds = LAST_BOUNDS.get(i);
                if (mouseX >= bounds.x() && mouseX <= bounds.x() + bounds.width()
                        && mouseY >= bounds.y() && mouseY <= bounds.y() + bounds.height()) {
                    Point point = POSITIONS.get(bounds.id());
                    dragging = bounds.id();
                    dragOffsetX = (int) mouseX - point.x();
                    dragOffsetY = (int) mouseY - point.y();
                    break;
                }
            }
        }

        if (leftDown && dragging != null) {
            Bounds bounds = findBounds(dragging);
            int maxX = Math.max(0, client.getWindow().getScaledWidth() - (bounds == null ? 20 : bounds.width()));
            int maxY = Math.max(0, client.getWindow().getScaledHeight() - (bounds == null ? 20 : bounds.height()));
            int x = Math.max(0, Math.min(maxX, (int) mouseX - dragOffsetX));
            int y = Math.max(0, Math.min(maxY, (int) mouseY - dragOffsetY));
            POSITIONS.put(dragging, new Point(x, y));
        }

        if (!leftDown) dragging = null;
        leftWasDown = leftDown;
    }

    private static Bounds findBounds(String id) {
        for (Bounds bounds : LAST_BOUNDS) if (bounds.id().equals(id)) return bounds;
        return null;
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options == null) return;

        LAST_BOUNDS.clear();
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int y = 10;
        boolean editing = client.currentScreen instanceof ChatScreen;

        if (ModuleManager.isEnabled("Watermark")) {
            drawWatermark(context, 8, y);
            y += 22;
        }

        if (false && ModuleManager.isEnabled("CombatInfo")) {
            drawPanel(context, "combat-info", 8, y, String.format(Locale.ROOT, "HP %.1f  |  Food %d",
                    client.player.getHealth(), client.player.getHungerManager().getFoodLevel()));
            y += 22;
        }

        if (ModuleManager.isEnabled("ArmorStatus") || ModuleManager.isEnabled("ArmorHUD")) {
            StringBuilder armor = new StringBuilder("Armor  ");
            boolean hasArmor = false;
            for (ItemStack stack : client.player.getArmorItems()) {
                if (stack.isEmpty()) continue;
                if (hasArmor) armor.append("  ");
                hasArmor = true;
                if (stack.getMaxDamage() > 0) {
                    int remaining = Math.max(0, 100 - Math.round(
                            stack.getDamage() * 100.0F / stack.getMaxDamage()));
                    armor.append(remaining).append('%');
                } else {
                    armor.append(stack.getCount());
                }
            }
            if (!hasArmor) armor.append("—");
            drawPanel(context, "armor", 8, y, armor.toString());
            y += 22;
        }

        if (false && ModuleManager.isEnabled("TotemCounter")) {
            drawPanel(context, "totems", 8, y, "Totems  " + countItem(client, Items.TOTEM_OF_UNDYING));
            y += 22;
        }

        if (ModuleManager.isEnabled("PotionHUD")) {
            for (var effect : client.player.getActiveStatusEffects().values()) {
                String id = effect.getTranslationKey();
                String label = id.replace("effect.minecraft.", "").replace('_', ' ');
                String duration = effect.isInfinite() ? "∞" : Math.max(0, effect.getDuration() / 20) + "s";
                drawPanel(context, "potion-" + id, 8, y, label + "  " + duration);
                y += 20;
            }
        }

        if (ModuleManager.isEnabled("Coordinates")) {
            drawPanel(context, "coordinates", 8, y, String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()));
            y += 22;
        }

        if (false && ModuleManager.isEnabled("MobCounter")) {
            int mobs = client.world.getEntitiesByClass(
                    HostileEntity.class,
                    client.player.getBoundingBox().expand(32.0),
                    HostileEntity::isAlive
            ).size();
            drawPanel(context, "mob-counter", 8, y, "Hostile mobs  " + mobs);
            y += 22;
        }

        if (ModuleManager.isEnabled("FPS")) {
            drawPanel(context, "fps", 8, y, "FPS  " + client.getCurrentFps());
            y += 22;
        }

        if (ModuleManager.isEnabled("Ping") && client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                drawPanel(context, "ping", 8, y, "Ping  " + entry.getLatency() + " ms");
                y += 22;
            }
        }

        if (false && ModuleManager.isEnabled("Speedometer")) {
            double speed = client.player.getVelocity().horizontalLength() * 20.0;
            drawPanel(context, "speedometer", 8, y, String.format(Locale.ROOT, "Speed  %.2f blocks/s", speed));
            y += 22;
        }

        if (false && ModuleManager.isEnabled("Direction")) {
            float yaw = client.player.getYaw() % 360.0F;
            if (yaw < 0.0F) yaw += 360.0F;
            String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            String direction = directions[Math.round(yaw / 45.0F) & 7];
            drawPanel(context, "direction", 8, y, String.format(Locale.ROOT, "Facing  %s  (%.0f°)", direction, yaw));
            y += 22;
        }

        if (ModuleManager.isEnabled("CPS")) {
            CpsCounterModule cps = (CpsCounterModule) ModuleManager.get("CPS");
            drawPanel(context, "cps", 8, y, "CPS  L " + cps.leftCps() + "  |  R " + cps.rightCps());
            y += 22;
        }

        if (ModuleManager.isEnabled("TargetHUD")
                && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()) {
            String details = String.format(Locale.ROOT, "%s  |  %.1f HP  |  %.1fm",
                    target.getDisplayName().getString(), target.getHealth(),
                    Math.sqrt(client.player.squaredDistanceTo(target)));
            drawPanel(context, "target-hud", width - client.textRenderer.getWidth(details) - 22, 10, details);
        }

        if (false && ModuleManager.isEnabled("EntityList")) {
            List<LivingEntity> visible = client.world.getEntitiesByClass(
                    LivingEntity.class,
                    client.player.getBoundingBox().expand(24.0),
                    entity -> entity != client.player && entity.isAlive() && client.player.canSee(entity)
                            && (entity instanceof PlayerEntity || entity instanceof HostileEntity)
            );
            visible.sort(Comparator.comparingDouble(client.player::squaredDistanceTo));
            List<String> lines = new ArrayList<>();
            for (int i = 0; i < Math.min(6, visible.size()); i++) {
                LivingEntity entity = visible.get(i);
                lines.add(String.format(Locale.ROOT, "%s  %.1fm",
                        entity.getDisplayName().getString(),
                        Math.sqrt(client.player.squaredDistanceTo(entity))));
            }
            if (!lines.isEmpty()) {
                drawMultilinePanel(context, "entity-list",
                        width - 150, height / 3, "VISIBLE ENTITIES", lines);
            }
        }

        if (false && ModuleManager.isEnabled("SessionTimer")) {
            long seconds = (System.currentTimeMillis() - SESSION_STARTED) / 1000L;
            String timer = String.format(Locale.ROOT, "SESSION  %02d:%02d:%02d",
                    seconds / 3600, (seconds / 60) % 60, seconds % 60);
            drawPanel(context, "session-timer", (width - client.textRenderer.getWidth(timer) - 22) / 2, 8, timer);
        }

        if (ModuleManager.isEnabled("Crosshair")) {
            Point point = getPosition("crosshair", width / 2 - 8, height / 2 - 8, 16, 16);
            registerBounds("crosshair", point.x(), point.y(), 16, 16);
            drawCustomCrosshair(context, point.x() + 8, point.y() + 8);
        }

        if (ModuleManager.isEnabled("Keystrokes")) {
            Point point = getPosition("keystrokes", 8, height - 92, 132, 66);
            registerBounds("keystrokes", point.x(), point.y(), 132, 66);
            drawKeystrokes(context, client, point.x(), point.y());
        }

        if (ModuleManager.isEnabled("ArrayList")) {
            List<Module> enabled = ModuleManager.all().stream()
                    .filter(Module::enabled)
                    .sorted(Comparator.comparingInt(
                            (Module module) -> client.textRenderer.getWidth(module.name())).reversed())
                    .toList();
            if (!enabled.isEmpty()) {
                int widgetWidth = enabled.stream().mapToInt(module ->
                        client.textRenderer.getWidth(module.name())).max().orElse(40) + 12;
                int widgetHeight = enabled.size() * 13 + 6;
                Point point = getPosition("array-list", width - widgetWidth - 8, 8, widgetWidth, widgetHeight);
                registerBounds("array-list", point.x(), point.y(), widgetWidth, widgetHeight);
                int listY = point.y() + 3;
                for (Module module : enabled) {
                    String name = module.name();
                    int x = point.x() + widgetWidth - client.textRenderer.getWidth(name) - 5;
                    context.fill(point.x(), listY - 2, point.x() + widgetWidth, listY + 11, 0xAA101827);
                    context.fill(point.x(), listY - 2, point.x() + 2, listY + 11, 0xFF9B6BFF);
                    context.drawTextWithShadow(client.textRenderer, name, x, listY, 0xFFB6A0FF);
                    listY += 13;
                }
            }
        }

        if (editing) {
            String hint = dragging == null
                    ? "HUD EDIT  •  DRAG PANELS WITH LEFT MOUSE"
                    : "MOVING: " + dragging.toUpperCase(Locale.ROOT);
            int hintWidth = client.textRenderer.getWidth(hint);
            context.fill((width - hintWidth) / 2 - 8, height - 28,
                    (width + hintWidth) / 2 + 8, height - 8, 0xD90B1020);
            context.drawTextWithShadow(client.textRenderer, hint,
                    (width - hintWidth) / 2, height - 22, 0xFF8FD7FF);
        }
    }

    private static Point getPosition(String id, int defaultX, int defaultY, int widgetWidth, int widgetHeight) {
        Point point = POSITIONS.computeIfAbsent(id, key -> new Point(defaultX, defaultY));
        return point;
    }

    private static void registerBounds(String id, int x, int y, int width, int height) {
        LAST_BOUNDS.add(new Bounds(id, x, y, width, height));
    }

    private static void drawWatermark(DrawContext context, int defaultX, int defaultY) {
        MinecraftClient client = MinecraftClient.getInstance();
        String version = "WINTER  •  1.21.4";
        String season = "MERRY CHRISTMAS";
        int panelWidth = 174 + client.textRenderer.getWidth(version);
        Point point = getPosition("watermark", defaultX, defaultY, panelWidth, 38);
        registerBounds("watermark", point.x(), point.y(), panelWidth, 38);

        // Frosted midnight glass with a moving cyan-violet top edge.
        context.fill(point.x(), point.y(), point.x() + panelWidth, point.y() + 38, 0xE90A1020);
        context.fillGradient(point.x(), point.y(), point.x() + panelWidth, point.y() + 2,
                rainbowColor(0), rainbowColor(180));
        context.fill(point.x(), point.y() + 36, point.x() + panelWidth, point.y() + 38, 0xFF253653);
        context.fill(point.x() + 1, point.y() + 3, point.x() + panelWidth - 1,
                point.y() + 4, 0x553FE4FF);

        // Custom YGPT monogram: icy snowflake crest and angular violet/cyan mark.
        int lx = point.x() + 8;
        int ly = point.y() + 8;
        context.fill(lx + 9, ly, lx + 13, ly + 22, 0xFF75E7FF);
        context.fill(lx, ly + 9, lx + 22, ly + 13, 0xFF9B7BFF);
        context.fill(lx + 3, ly + 3, lx + 7, ly + 7, 0xFFEAFBFF);
        context.fill(lx + 15, ly + 3, lx + 19, ly + 7, 0xFFEAFBFF);
        context.fill(lx + 3, ly + 15, lx + 7, ly + 19, 0xFFEAFBFF);
        context.fill(lx + 15, ly + 15, lx + 19, ly + 19, 0xFFEAFBFF);
        context.fill(lx + 10, ly + 5, lx + 12, ly + 17, 0xFFFFFFFF);
        context.fill(lx + 5, ly + 10, lx + 17, ly + 12, 0xFFFFFFFF);

        context.drawTextWithShadow(client.textRenderer, "YGPT",
                point.x() + 39, point.y() + 6, 0xFFFFFFFF);
        context.drawTextWithShadow(client.textRenderer, season,
                point.x() + 40, point.y() + 20, 0xFF8FE9FF);
        int versionX = point.x() + panelWidth - client.textRenderer.getWidth(version) - 9;
        context.drawTextWithShadow(client.textRenderer, version,
                versionX, point.y() + 10, 0xFFD5DDF4);

        // Tiny seasonal sparkles along the lower edge.
        long pulse = System.currentTimeMillis() / 350L;
        for (int i = 0; i < 5; i++) {
            int sx = point.x() + panelWidth - 12 - i * 8;
            int sy = point.y() + 29 + (int) ((pulse + i) % 2);
            context.fill(sx, sy, sx + 2, sy + 2, i % 2 == 0 ? 0xFFFFD98A : 0xFF8FE9FF);
        }
    }

    private static int rainbowColor(long offset) {
        float hue = (System.currentTimeMillis() % 6500L + offset * 10L) / 6500.0F;
        return 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, 0.72F, 1.0F) & 0xFFFFFF);
    }

    private static void drawPanel(DrawContext context, String id, int defaultX, int defaultY, String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        int textWidth = client.textRenderer.getWidth(text);
        int panelWidth = textWidth + 14;
        Point point = getPosition(id, defaultX, defaultY, panelWidth, 17);
        registerBounds(id, point.x(), point.y(), panelWidth, 17);
        boolean selected = id.equals(dragging);
        context.fill(point.x(), point.y(), point.x() + panelWidth, point.y() + 17,
                selected ? 0xE8305478 : 0xB80B1020);
        context.fill(point.x(), point.y(), point.x() + 2, point.y() + 17, 0xFF9B6BFF);
        if (client.currentScreen instanceof ChatScreen) {
            context.fill(point.x(), point.y(), point.x() + panelWidth, point.y() + 1, 0xB854D6FF);
            context.fill(point.x(), point.y() + 16, point.x() + panelWidth, point.y() + 17, 0xB854D6FF);
        }
        context.drawTextWithShadow(client.textRenderer, text, point.x() + 7, point.y() + 4, 0xFFE9EEFF);
    }

    private static void drawMultilinePanel(DrawContext context, String id, int defaultX,
                                           int defaultY, String title, List<String> lines) {
        MinecraftClient client = MinecraftClient.getInstance();
        int textWidth = Math.max(client.textRenderer.getWidth(title),
                lines.stream().mapToInt(client.textRenderer::getWidth).max().orElse(20));
        int panelWidth = textWidth + 14;
        int panelHeight = 21 + lines.size() * 13;
        Point point = getPosition(id, defaultX, defaultY, panelWidth, panelHeight);
        registerBounds(id, point.x(), point.y(), panelWidth, panelHeight);
        context.fill(point.x(), point.y(), point.x() + panelWidth, point.y() + panelHeight, 0xB80B1020);
        context.fill(point.x(), point.y(), point.x() + 2, point.y() + panelHeight, 0xFF9B6BFF);
        context.drawTextWithShadow(client.textRenderer, title,
                point.x() + 7, point.y() + 4, 0xFF8FD7FF);
        for (int i = 0; i < lines.size(); i++) {
            context.drawTextWithShadow(client.textRenderer, lines.get(i),
                    point.x() + 7, point.y() + 17 + i * 13, 0xFFE9EEFF);
        }
    }

    private static void drawCustomCrosshair(DrawContext context, int centerX, int centerY) {
        int color = 0xFFEAF4FF;
        context.fill(centerX - 1, centerY - 1, centerX + 2, centerY + 2, color);
        context.fill(centerX - 1, centerY - 7, centerX + 2, centerY - 3, color);
        context.fill(centerX - 1, centerY + 4, centerX + 2, centerY + 8, color);
        context.fill(centerX - 7, centerY - 1, centerX - 3, centerY + 2, color);
        context.fill(centerX + 4, centerY - 1, centerX + 8, centerY + 2, color);
    }

    private static void drawKeystrokes(DrawContext context, MinecraftClient client, int x, int y) {
        drawKey(context, x + 24, y, "W", client.options.forwardKey.isPressed());
        drawKey(context, x, y + 22, "A", client.options.leftKey.isPressed());
        drawKey(context, x + 24, y + 22, "S", client.options.backKey.isPressed());
        drawKey(context, x + 48, y + 22, "D", client.options.rightKey.isPressed());
        drawKey(context, x, y + 44, "SPACE", client.options.jumpKey.isPressed(), 72);
        drawKey(context, x + 78, y + 44, "SHIFT", client.options.sneakKey.isPressed(), 48);
    }

    private static void drawKey(DrawContext context, int x, int y, String label, boolean pressed) {
        drawKey(context, x, y, label, pressed, 22);
    }

    private static void drawKey(DrawContext context, int x, int y, String label,
                                boolean pressed, int width) {
        int background = pressed ? 0xE84A8AC8 : 0xB80B1020;
        context.fill(x, y, x + width, y + 20, background);
        context.fill(x, y, x + width, y + 1, pressed ? 0xFF78D8FF : 0xFF303A51);
        int textWidth = MinecraftClient.getInstance().textRenderer.getWidth(label);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, label,
                x + (width - textWidth) / 2, y + 6, 0xFFEAF4FF);
    }

    private static int countItem(MinecraftClient client, net.minecraft.item.Item item) {
        int count = 0;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = client.player.getInventory().getStack(slot);
            if (stack.isOf(item)) count += stack.getCount();
        }
        ItemStack offhand = client.player.getOffHandStack();
        if (offhand.isOf(item)) count += offhand.getCount();
        return count;
    }
}
