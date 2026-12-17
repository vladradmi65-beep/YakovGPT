package com.yakovgpt.client.hud;

import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.ModuleManager;
import com.yakovgpt.client.module.impl.CpsCounterModule;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class HudRenderer {
    private static final long SESSION_STARTED = System.currentTimeMillis();

    private HudRenderer() {}

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options == null) return;

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int y = 10;

        if (ModuleManager.isEnabled("Watermark")) {
            drawPanel(context, 8, y, "YakovGPT  |  1.21.4");
            y += 22;
        }

        if (ModuleManager.isEnabled("CombatInfo")) {
            drawPanel(context, 8, y, String.format(Locale.ROOT, "HP %.1f  |  Food %d",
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
            drawPanel(context, 8, y, armor.toString());
            y += 22;
        }

        if (ModuleManager.isEnabled("TotemCounter")) {
            drawPanel(context, 8, y, "Totems  " + countItem(client, Items.TOTEM_OF_UNDYING));
            y += 22;
        }

        if (ModuleManager.isEnabled("PotionHUD")) {
            for (var effect : client.player.getActiveStatusEffects().values()) {
                String label = effect.getTranslationKey()
                        .replace("effect.minecraft.", "")
                        .replace('_', ' ');
                String duration = effect.isInfinite()
                        ? "∞"
                        : Math.max(0, effect.getDuration() / 20) + "s";
                drawPanel(context, 8, y, label + "  " + duration);
                y += 20;
            }
        }

        if (ModuleManager.isEnabled("Coordinates")) {
            drawPanel(context, 8, y, String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()));
            y += 22;
        }

        if (ModuleManager.isEnabled("MobCounter")) {
            int mobs = client.world.getEntitiesByClass(
                    HostileEntity.class,
                    client.player.getBoundingBox().expand(32.0),
                    HostileEntity::isAlive
            ).size();
            drawPanel(context, 8, y, "Hostile mobs  " + mobs);
            y += 22;
        }

        if (ModuleManager.isEnabled("FPS")) {
            drawPanel(context, 8, y, "FPS  " + client.getCurrentFps());
            y += 22;
        }

        if (ModuleManager.isEnabled("Ping") && client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                drawPanel(context, 8, y, "Ping  " + entry.getLatency() + " ms");
                y += 22;
            }
        }

        if (ModuleManager.isEnabled("Speedometer")) {
            double speed = client.player.getVelocity().horizontalLength() * 20.0;
            drawPanel(context, 8, y, String.format(Locale.ROOT, "Speed  %.2f blocks/s", speed));
            y += 22;
        }

        if (ModuleManager.isEnabled("Direction")) {
            float yaw = client.player.getYaw() % 360.0F;
            if (yaw < 0.0F) yaw += 360.0F;
            String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            String direction = directions[Math.round(yaw / 45.0F) & 7];
            drawPanel(context, 8, y, String.format(Locale.ROOT, "Facing  %s  (%.0f°)", direction, yaw));
            y += 22;
        }

        if (ModuleManager.isEnabled("CPS")) {
            CpsCounterModule cps = (CpsCounterModule) ModuleManager.get("CPS");
            drawPanel(context, 8, y, "CPS  L " + cps.leftCps() + "  |  R " + cps.rightCps());
        }

        if (ModuleManager.isEnabled("TargetHUD")
                && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target
                && target.isAlive()) {
            String details = String.format(Locale.ROOT, "%s  |  %.1f HP  |  %.1fm",
                    target.getDisplayName().getString(), target.getHealth(),
                    Math.sqrt(client.player.squaredDistanceTo(target)));
            drawPanel(context, width - client.textRenderer.getWidth(details) - 22, 10, details);
        }

        if (ModuleManager.isEnabled("EntityList")) {
            List<LivingEntity> visible = client.world.getEntitiesByClass(
                    LivingEntity.class,
                    client.player.getBoundingBox().expand(24.0),
                    entity -> entity != client.player && entity.isAlive() && client.player.canSee(entity)
                            && (entity instanceof PlayerEntity || entity instanceof HostileEntity)
            );
            visible.sort(Comparator.comparingDouble(client.player::squaredDistanceTo));
            int listY = height / 3;
            int count = Math.min(6, visible.size());
            for (int i = 0; i < count; i++) {
                LivingEntity entity = visible.get(i);
                double distance = Math.sqrt(client.player.squaredDistanceTo(entity));
                String label = String.format(Locale.ROOT, "%s  %.1fm",
                        entity.getDisplayName().getString(), distance);
                drawPanel(context, width - client.textRenderer.getWidth(label) - 22,
                        listY, label);
                listY += 21;
            }
        }

        if (ModuleManager.isEnabled("SessionTimer")) {
            long seconds = (System.currentTimeMillis() - SESSION_STARTED) / 1000L;
            String timer = String.format(Locale.ROOT, "SESSION  %02d:%02d:%02d",
                    seconds / 3600, (seconds / 60) % 60, seconds % 60);
            drawPanel(context, (width - client.textRenderer.getWidth(timer) - 22) / 2,
                    8, timer);
        }

        if (ModuleManager.isEnabled("Crosshair")) {
            drawCustomCrosshair(context, width / 2, height / 2);
        }

        if (ModuleManager.isEnabled("Keystrokes")) {
            drawKeystrokes(context, client, 8, height - 92);
        }

        if (ModuleManager.isEnabled("ArrayList")) {
            List<Module> enabled = ModuleManager.all().stream()
                    .filter(Module::enabled)
                    .sorted(Comparator.comparingInt(
                            (Module module) -> client.textRenderer.getWidth(module.name())).reversed())
                    .toList();
            int listY = 10;
            for (Module module : enabled) {
                String name = module.name();
                int x = width - client.textRenderer.getWidth(name) - 12;
                context.fill(x - 5, listY - 3, width - 5, listY + 10, 0xAA101827);
                context.fill(x - 2, listY - 3, x, listY + 10, 0xFF9B6BFF);
                context.drawTextWithShadow(client.textRenderer, name, x + 2, listY, 0xFFB6A0FF);
                listY += 13;
            }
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

    private static void drawPanel(DrawContext context, int x, int y, String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        int textWidth = client.textRenderer.getWidth(text);
        context.fill(x, y, x + textWidth + 14, y + 17, 0xB80B1020);
        context.fill(x, y, x + 2, y + 17, 0xFF9B6BFF);
        context.drawTextWithShadow(client.textRenderer, text, x + 7, y + 4, 0xFFE9EEFF);
    }
}
