package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import net.minecraft.client.MinecraftClient;

public final class FullbrightModule extends Module {
    private Double previousGamma;

    public FullbrightModule() {
        super("Fullbright", "Sets client brightness to maximum", Category.VISUALS);
    }

    @Override
    public void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;
        previousGamma = client.options.getGamma().getValue();
        client.options.getGamma().setValue(1.0);
    }

    @Override
    public void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null && previousGamma != null) {
            client.options.getGamma().setValue(previousGamma);
        }
        previousGamma = null;
    }
}
