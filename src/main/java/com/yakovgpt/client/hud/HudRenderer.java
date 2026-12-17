package com.yakovgpt.client.hud;

import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayDeque;
import java.util.Deque;

public final class HudRenderer {
    private static final Deque<Long> ATTACK_CLICKS = new ArrayDeque<>();
    private static boolean previousAttackDown;

    private HudRenderer() {}

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options == null) return;

        long now = System.currentTimeMillis();
        boolean attackDown = client.options.attackKey.isPressed();
        if (attackDown && !previousAttackDown) ATTACK_CLICKS.addLast(now);
        previousAttackDown = attackDown;
        while (!ATTACK_CLICKS.isEmpty() && now - ATTACK_CLICKS.peekFirst() > 1000L) {
            ATTACK_CLICKS.removeFirst();
        }

        int width = client.getWindow().getScaledWidth();
        int y = 10;

        if (ModuleManager.isEnabled("Watermark")) {
            drawPanel(context, 8, y, "YakovGPT  |  1.21.4");
            y += 22;
        }

        if (ModuleManager.isEnabled("CombatInfo")) {
            drawPanel(context, 8, y, String.format("HP %.1f  |  Food %d",
                    client.player.getHealth(), client.player.getHungerManager().getFoodLevel()));
            y += 22;
        }

        if (ModuleManager.isEnabled("CPSCounter")) {
            drawPanel(context, 8, y, "CPS  " + ATTACK_CLICKS.size());
            y += 22;
        }

        if (ModuleManager.isEnabled("AttackCooldown")) {
            int percent = Math.round(client.player.getAttackCooldownProgress(0.0F) * 100.0F);
            drawPanel(context, 8, y, "Attack cooldown  " + percent + "%");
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
            int count = countItem(client, Items.TOTEM_OF_UNDYING);
            drawPanel(context, 8, y, "Totems  " + count);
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
            drawPanel(context, 8, y, String.format("XYZ  %.1f  %.1f  %.1f",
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
        }

        if (ModuleManager.isEnabled("ArrayList")) {
            int listY = 10;
            for (Module module : ModuleManager.all()) {
                if (!module.enabled()) continue;
                String name = module.name();
                int x = width - client.textRenderer.getWidth(name) - 10;
                context.fill(x - 5, listY - 3, width - 5, listY + 10, 0xAA101827);
                context.drawTextWithShadow(client.textRenderer, name, x, listY, 0xFFB6A0FF);
                listY += 13;
            }
        }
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
