package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.util.Hand;

public final class AutoInvizkaModule extends Module {
    private final NumberSetting refreshAt = addSetting(new NumberSetting(
            "Refresh At", "Refresh invisibility below this many seconds", 12, 3, 45, 1
    ));
    private final NumberSetting cooldown = addSetting(new NumberSetting(
            "Cooldown", "Minimum delay between potion attempts", 8, 3, 30, 1
    ));

    private boolean usingPotion;
    private boolean sawUseAnimation;
    private int useTicks;
    private int previousSlot = -1;
    private int potionSlot = -1;
    private long nextAttemptAt;

    public AutoInvizkaModule() {
        super("AutoInvizka", "Drinks a hotbar invisibility potion when needed", Category.PVE);
    }

    @Override
    public void onDisable() {
        restoreSlot();
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null) return;

        var player = client.player;
        var inventory = player.getInventory();

        if (usingPotion) {
            useTicks++;
            if (player.isUsingItem()) {
                sawUseAnimation = true;
            } else if (sawUseAnimation || useTicks > 4) {
                restoreSlot();
                nextAttemptAt = System.currentTimeMillis() + (long) (cooldown.number() * 1000L);
            }
            return;
        }

        StatusEffectInstance invisibility = player.getStatusEffect(StatusEffects.INVISIBILITY);
        if (invisibility != null && (invisibility.isInfinite()
                || invisibility.getDuration() > refreshAt.number() * 20.0)) return;
        if (System.currentTimeMillis() < nextAttemptAt || player.isUsingItem()) return;

        for (int slot = 0; slot < 9; slot++) {
            if (!isInvisibilityPotion(inventory.getStack(slot))) continue;

            previousSlot = inventory.selectedSlot;
            potionSlot = slot;
            inventory.setSelectedSlot(slot);
            client.interactionManager.interactItem(player, Hand.MAIN_HAND);
            usingPotion = true;
            sawUseAnimation = false;
            useTicks = 0;
            return;
        }
    }

    private boolean isInvisibilityPotion(ItemStack stack) {
        if (!stack.isOf(Items.POTION)) return false;
        PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) return false;
        return contents.potion().filter(potion ->
                potion.equals(Potions.INVISIBILITY) || potion.equals(Potions.LONG_INVISIBILITY)
        ).isPresent();
    }

    private void restoreSlot() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && previousSlot >= 0 && previousSlot < 9
                && client.player.getInventory().selectedSlot == potionSlot) {
            client.player.getInventory().setSelectedSlot(previousSlot);
        }
        usingPotion = false;
        sawUseAnimation = false;
        useTicks = 0;
        previousSlot = -1;
        potionSlot = -1;
    }
}
