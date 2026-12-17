package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import net.minecraft.client.MinecraftClient;

public final class AutoSprintModule extends Module {
    public AutoSprintModule() {
        super("AutoSprint", "Keeps sprint enabled while moving", Category.PLAYER);
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        boolean moving = client.player.getVelocity().horizontalLengthSquared() > 0.001;
        if (moving && !client.player.isSneaking() && !client.player.isUsingItem()) {
            client.player.setSprinting(true);
        }
    }
}
