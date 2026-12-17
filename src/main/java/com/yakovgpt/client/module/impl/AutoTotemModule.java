package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public final class AutoTotemModule extends Module {
    private long nextSwapAt;

    public AutoTotemModule() {
        super("AutoTotem", "Moves a totem into the offhand when needed", Category.PLAYER);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.interactionManager == null
                || client.currentScreen != null || System.currentTimeMillis() < nextSwapAt) return;

        var player = client.player;
        if (player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        var inventory = player.getInventory();
        for (int slot = 0; slot < 36; slot++) {
            if (!inventory.getStack(slot).isOf(Items.TOTEM_OF_UNDYING)) continue;

            int containerSlot = slot < 9 ? slot + 36 : slot;
            client.interactionManager.clickSlot(
                    player.currentScreenHandler.syncId,
                    containerSlot,
                    40,
                    SlotActionType.SWAP,
                    player
            );
            nextSwapAt = System.currentTimeMillis() + 1200L;
            return;
        }
    }
}
