package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.Hand;

public final class AutoEatModule extends Module {
    private final NumberSetting hunger = addSetting(new NumberSetting(
            "Hunger", "Start eating at or below this food level", 14, 1, 19, 1
    ));

    private boolean usingFood;
    private boolean sawUseAnimation;
    private int useTicks;
    private int previousSlot = -1;
    private int foodSlot = -1;
    private long nextEatAt;

    public AutoEatModule() {
        super("AutoEat", "Automatically eats food from the hotbar", Category.PVE);
    }

    @Override
    public void onDisable() {
        restoreSlot();
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null || client.currentScreen != null) return;
        var player = client.player;
        var inventory = player.getInventory();

        if (usingFood) {
            useTicks++;
            if (player.isUsingItem()) {
                sawUseAnimation = true;
            } else if (sawUseAnimation || useTicks > 4) {
                restoreSlot();
                nextEatAt = System.currentTimeMillis() + 700L;
            }
            return;
        }

        if (player.getHungerManager().getFoodLevel() > hunger.number()
                || player.isUsingItem() || System.currentTimeMillis() < nextEatAt) return;

        for (int slot = 0; slot < 9; slot++) {
            var stack = inventory.getStack(slot);
            if (stack.isEmpty() || stack.get(DataComponentTypes.FOOD) == null) continue;

            previousSlot = inventory.selectedSlot;
            foodSlot = slot;
            inventory.setSelectedSlot(slot);
            client.interactionManager.interactItem(player, Hand.MAIN_HAND);
            usingFood = true;
            sawUseAnimation = false;
            useTicks = 0;
            return;
        }
    }

    private void restoreSlot() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && previousSlot >= 0 && previousSlot < 9
                && client.player.getInventory().selectedSlot == foodSlot) {
            client.player.getInventory().setSelectedSlot(previousSlot);
        }
        usingFood = false;
        sawUseAnimation = false;
        useTicks = 0;
        previousSlot = -1;
        foodSlot = -1;
    }
}
