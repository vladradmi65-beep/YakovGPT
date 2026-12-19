package com.yakovgpt.client.gui;

import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.ModuleManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;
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
import java.util.ArrayDeque;

public final class WatermarkOverlay {
    private static final Identifier LOGO = Identifier.of("yakovgpt", "textures/gui/ygpt_logo.png");
    private static final Identifier LAYER = Identifier.of("yakovgpt", "watermark");
    private static final int PURPLE = 0xFF9B72FF;
    private static final int BLUE = 0xFF51D8F2;
    private static final int PANEL = 0xE90C1020;
    private static final int TEXT = 0xFFF1ECFF;
    private static final int MUTED = 0xFF8492B0;
    private static final ArrayDeque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean wasLeftDown;
    private static boolean wasRightDown;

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
        if (ModuleManager.isEnabled("PotionHUD")) drawPotionHud(ctx, client, accent);
        if (ModuleManager.isEnabled("ArmorHUD")) drawArmorHud(ctx, client, screenWidth, accent);
        if (ModuleManager.isEnabled("TotemCounter")) drawTotemCounter(ctx, client, screenWidth, accent);
        if (ModuleManager.isEnabled("InventoryHUD")) drawInventoryHud(ctx, client, screenWidth, accent);
        if (ModuleManager.isEnabled("CooldownHUD")) drawCooldownHud(ctx, client, accent);
        if (ModuleManager.isEnabled("TargetHUD") || ModuleManager.isEnabled("RangeHUD"))
            drawCrosshairInfo(ctx, client, accent);
        if (ModuleManager.isEnabled("CPSCounter")) drawCps(ctx, client, screenWidth, accent);
        if (ModuleManager.isEnabled("HvHHelper")) drawHvHHelper(ctx, client, screenWidth, accent);
        if (ModuleManager.isEnabled("KeyStrokes")) drawKeyStrokes(ctx, client, screenWidth, accent);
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

    private static void drawPotionHud(DrawContext ctx, MinecraftClient client, int accent) {
        List<StatusEffectInstance> effects = new ArrayList<>(client.player.getStatusEffects());
        if (effects.isEmpty()) return;
        int x = 8, y = 114, width = 190;
        int shown = Math.min(effects.size(), 6);
        drawPanel(ctx, x, y, x + width, y + 15 + shown * 13, accent);
        ctx.drawTextWithShadow(client.textRenderer, "POTION EFFECTS", x + 8, y + 5, accent);
        for (int i = 0; i < shown; i++) {
            StatusEffectInstance effect = effects.get(i);
            String name = effect.getEffectType().value().getName().getString();
            int seconds = Math.max(0, effect.getDuration() / 20);
            String time = effect.isInfinite() ? "∞"
                    : String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            String amplifier = " " + (effect.getAmplifier() + 1);
            ctx.drawTextWithShadow(client.textRenderer,
                    trimText(client, name + amplifier, 112), x + 8, y + 18 + i * 13, TEXT);
            int timeWidth = client.textRenderer.getWidth(time);
            ctx.drawTextWithShadow(client.textRenderer, time, x + width - timeWidth - 8,
                    y + 18 + i * 13, MUTED);
        }
    }

    private static void drawArmorHud(DrawContext ctx, MinecraftClient client, int screenWidth, int accent) {
        var armor = client.player.getInventory().armor;
        int totalWidth = armor.size() * 23 + 12;
        int x = screenWidth / 2 - totalWidth / 2;
        int y = client.getWindow().getScaledHeight() - 74;
        drawPanel(ctx, x, y, x + totalWidth, y + 42, accent);
        for (int i = 0; i < armor.size(); i++) {
            ItemStack stack = armor.get(armor.size() - 1 - i);
            int itemX = x + 8 + i * 23;
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, itemX, y + 4);
                if (stack.isDamageable()) {
                    int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamage());
                    int percent = Math.round(remaining * 100.0F / Math.max(1, stack.getMaxDamage()));
                    int barWidth = 18 * percent / 100;
                    ctx.fill(itemX, y + 27, itemX + 18, y + 29, 0xFF30384C);
                    ctx.fill(itemX, y + 27, itemX + barWidth, y + 29,
                            percent > 50 ? 0xFF78E6BA : percent > 20 ? 0xFFFFC66D : 0xFFFF6B88);
                } else {
                    ctx.fill(itemX, y + 27, itemX + 18, y + 29, 0xFF78E6BA);
                }
            }
        }
        ctx.drawCenteredTextWithShadow(client.textRenderer, "ARMOR", screenWidth / 2, y + 32, MUTED);
    }

    private static void drawTotemCounter(DrawContext ctx, MinecraftClient client, int screenWidth, int accent) {
        int count = 0;
        for (ItemStack stack : client.player.getInventory().main)
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        for (ItemStack stack : client.player.getInventory().offHand)
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();

        int x = screenWidth - 92, y = client.getWindow().getScaledHeight() - 48;
        drawPanel(ctx, x, y, x + 84, y + 34, accent);
        ctx.drawItem(Items.TOTEM_OF_UNDYING.getDefaultStack(), x + 6, y + 8);
        ctx.drawTextWithShadow(client.textRenderer, "TOTEMS", x + 28, y + 5, MUTED);
        ctx.drawTextWithShadow(client.textRenderer, String.valueOf(count), x + 28, y + 17, TEXT);
    }

    private static void drawInventoryHud(DrawContext ctx, MinecraftClient client, int screenWidth, int accent) {
        int slots = 9;
        int slotSize = 20;
        int totalWidth = slots * slotSize + 8;
        int x = screenWidth / 2 - totalWidth / 2;
        int y = client.getWindow().getScaledHeight() - 49;
        drawPanel(ctx, x, y, x + totalWidth, y + 29, accent);
        var inventory = client.player.getInventory();
        for (int i = 0; i < slots; i++) {
            int slotX = x + 4 + i * slotSize;
            int color = inventory.selectedSlot == i ? 0xFF49366E : 0xFF171D2C;
            ctx.fill(slotX, y + 4, slotX + 19, y + 25, color);
            if (inventory.selectedSlot == i)
                ctx.fillGradient(slotX, y + 4, slotX + 19, y + 5, PURPLE, BLUE);
            ItemStack stack = inventory.getStack(i);
            if (!stack.isEmpty()) ctx.drawItem(stack, slotX + 1, y + 6);
        }
    }

    private static void drawCooldownHud(DrawContext ctx, MinecraftClient client, int accent) {
        ItemStack pearl = Items.ENDER_PEARL.getDefaultStack();
        ItemStack apple = Items.GOLDEN_APPLE.getDefaultStack();
        var cooldowns = client.player.getItemCooldownManager();
        int x = 8, y = client.getWindow().getScaledHeight() - 55;
        drawPanel(ctx, x, y, x + 176, y + 42, accent);
        ctx.drawTextWithShadow(client.textRenderer, "ITEM COOLDOWNS", x + 8, y + 5, accent);
        ctx.drawTextWithShadow(client.textRenderer,
                "Pearl  " + (cooldowns.isCoolingDown(pearl) ? "COOLDOWN" : "READY"),
                x + 8, y + 18, TEXT);
        ctx.drawTextWithShadow(client.textRenderer,
                "Golden Apple  " + (cooldowns.isCoolingDown(apple) ? "COOLDOWN" : "READY"),
                x + 8, y + 30, MUTED);
    }

    private static void drawCrosshairInfo(DrawContext ctx, MinecraftClient client, int accent) {
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        double distance = client.player.distanceTo(target);
        boolean showTarget = ModuleManager.isEnabled("TargetHUD");
        boolean showRange = ModuleManager.isEnabled("RangeHUD");
        int x = 8, y = client.getWindow().getScaledHeight() - 87;
        int height = showTarget && target instanceof LivingEntity ? 48 : 34;
        drawPanel(ctx, x, y, x + 194, y + height, accent);
        if (showTarget) {
            ctx.drawTextWithShadow(client.textRenderer,
                    trimText(client, target.getName().getString(), 166), x + 8, y + 6, TEXT);
            if (target instanceof LivingEntity living) {
                String health = String.format(java.util.Locale.ROOT, "HP  %.1f / %.1f",
                        living.getHealth(), living.getMaxHealth());
                ctx.drawTextWithShadow(client.textRenderer, health, x + 8, y + 20, MUTED);
            }
        }
        if (showRange) {
            String range = String.format(java.util.Locale.ROOT, "DISTANCE  %.2fm", distance);
            ctx.drawTextWithShadow(client.textRenderer, range, x + 8,
                    showTarget && target instanceof LivingEntity ? y + 34 : y + 10,
                    accent);
        }
    }

    private static void drawCps(DrawContext ctx, MinecraftClient client, int screenWidth, int accent) {
        long window = client.getWindow().getHandle();
        boolean leftDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
        boolean rightDown = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (leftDown && !wasLeftDown) LEFT_CLICKS.addLast(now);
        if (rightDown && !wasRightDown) RIGHT_CLICKS.addLast(now);
        wasLeftDown = leftDown;
        wasRightDown = rightDown;
        expireClicks(LEFT_CLICKS, now);
        expireClicks(RIGHT_CLICKS, now);

        int x = screenWidth - 112, y = 8;
        drawPanel(ctx, x, y, x + 104, y + 40, accent);
        ctx.drawTextWithShadow(client.textRenderer, "CPS", x + 8, y + 5, accent);
        ctx.drawTextWithShadow(client.textRenderer, "LMB  " + LEFT_CLICKS.size(), x + 8, y + 19, TEXT);
        ctx.drawTextWithShadow(client.textRenderer, "RMB  " + RIGHT_CLICKS.size(), x + 56, y + 19, TEXT);
    }

    private static void expireClicks(ArrayDeque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();
    }

    private static String trimText(MinecraftClient client, String value, int maxWidth) {
        String result = value;
        while (!result.isEmpty() && client.textRenderer.getWidth(result) > maxWidth)
            result = result.substring(0, result.length() - 1);
        return result;
    }

    private static void drawHvHHelper(DrawContext ctx, MinecraftClient client, int screenWidth, int accent) {
        var player = client.player;
        int x = screenWidth - 218;
        int y = 72;
        int width = 210;
        int row = 13;
        Entity target = client.crosshairTarget instanceof EntityHitResult hit ? hit.getEntity() : null;
        int rows = target instanceof LivingEntity ? 8 : 7;
        drawPanel(ctx, x, y, x + width, y + 21 + rows * row, accent);
        ctx.drawTextWithShadow(client.textRenderer, "HVH HELPER", x + 9, y + 6, accent);

        float hp = player.getHealth();
        float absorption = player.getAbsorptionAmount();
        int ping = -1;
        if (client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        int totems = countTotems(player);
        int armor = lowestArmorPercent(player);
        boolean pearlReady = !player.getItemCooldownManager().isCoolingDown(Items.ENDER_PEARL.getDefaultStack());
        boolean appleReady = !player.getItemCooldownManager().isCoolingDown(Items.GOLDEN_APPLE.getDefaultStack());

        String self = String.format(java.util.Locale.ROOT, "HP %.1f  ABS %.1f", hp, absorption);
        ctx.drawTextWithShadow(client.textRenderer, self, x + 9, y + 21, TEXT);
        ctx.drawTextWithShadow(client.textRenderer, "ARMOR " + armor + "%   TOTEMS " + totems,
                x + 9, y + 21 + row, armor <= 20 ? 0xFFFF788C : TEXT);
        ctx.drawTextWithShadow(client.textRenderer,
                "PING " + (ping < 0 ? "--" : ping + " ms") + "   PEARL " + (pearlReady ? "READY" : "WAIT"),
                x + 9, y + 21 + row * 2, MUTED);
        ctx.drawTextWithShadow(client.textRenderer,
                "GAPPLE " + (appleReady ? "READY" : "WAIT"), x + 9, y + 21 + row * 3, MUTED);

        if (target instanceof LivingEntity living && target != player) {
            String name = trimText(client, target.getName().getString(), 180);
            String targetHp = String.format(java.util.Locale.ROOT, "TARGET HP %.1f / %.1f",
                    living.getHealth(), living.getMaxHealth());
            String distance = String.format(java.util.Locale.ROOT, "DIST %.1fm",
                    player.distanceTo(target));
            ctx.fill(x + 7, y + 21 + row * 4, x + width - 7, y + 22 + row * 4, 0xFF34415D);
            ctx.drawTextWithShadow(client.textRenderer, name, x + 9, y + 21 + row * 4, accent);
            ctx.drawTextWithShadow(client.textRenderer, targetHp, x + 9, y + 21 + row * 5, TEXT);
            ctx.drawTextWithShadow(client.textRenderer, distance, x + 9, y + 21 + row * 6, MUTED);
        }
    }

    private static int countTotems(PlayerEntity player) {
        int total = 0;
        for (ItemStack stack : player.getInventory().main)
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) total += stack.getCount();
        for (ItemStack stack : player.getInventory().offHand)
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) total += stack.getCount();
        return total;
    }

    private static int lowestArmorPercent(PlayerEntity player) {
        int lowest = 100;
        boolean found = false;
        for (ItemStack stack : player.getInventory().armor) {
            if (!stack.isEmpty() && stack.isDamageable()) {
                found = true;
                int remaining = stack.getMaxDamage() - stack.getDamage();
                lowest = Math.min(lowest, Math.round(remaining * 100.0F / Math.max(1, stack.getMaxDamage())));
            }
        }
        return found ? lowest : 100;
    }

    private static void drawKeyStrokes(DrawContext ctx, MinecraftClient client, int screenWidth, int accent) {
        int x = screenWidth - 116;
        int y = client.getWindow().getScaledHeight() - 158;
        drawPanel(ctx, x, y, x + 108, y + 88, accent);
        drawKey(ctx, client, "W", x + 39, y + 5, client.options.forwardKey.isPressed());
        drawKey(ctx, client, "A", x + 14, y + 29, client.options.leftKey.isPressed());
        drawKey(ctx, client, "S", x + 39, y + 29, client.options.backKey.isPressed());
        drawKey(ctx, client, "D", x + 64, y + 29, client.options.rightKey.isPressed());
        drawKey(ctx, client, "SPACE", x + 14, y + 53, client.options.jumpKey.isPressed(), 80);
        drawKey(ctx, client, "LMB", x + 14, y + 72, client.options.attackKey.isPressed(), 38);
        drawKey(ctx, client, "RMB", x + 56, y + 72, client.options.useKey.isPressed(), 38);
    }

    private static void drawKey(DrawContext ctx, MinecraftClient client, String text,
                                int x, int y, boolean pressed) {
        drawKey(ctx, client, text, x, y, pressed, 22);
    }

    private static void drawKey(DrawContext ctx, MinecraftClient client, String text,
                                int x, int y, boolean pressed, int width) {
        int background = pressed ? 0xFF49366E : 0xFF171D2C;
        ctx.fill(x, y, x + width, y + 18, background);
        if (pressed) ctx.fillGradient(x, y, x + width, y + 2, PURPLE, BLUE);
        ctx.drawCenteredTextWithShadow(client.textRenderer, text,
                x + width / 2, y + 5, pressed ? TEXT : MUTED);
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
