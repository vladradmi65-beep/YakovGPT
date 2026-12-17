package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;

public final class EventHelperModule extends Module {
    private final NumberSetting interval = addSetting(new NumberSetting(
            "Interval", "Seconds between /event refreshes", 60, 10, 300, 5
    ));
    private long nextCommandAt;

    public EventHelperModule() {
        super("EventHelper", "Runs the server /event command on a timer", Category.PVE);
    }

    @Override
    public void onEnable() {
        nextCommandAt = 0L;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.player.networkHandler == null
                || client.currentScreen != null) return;

        long now = System.currentTimeMillis();
        if (now < nextCommandAt) return;

        client.player.networkHandler.sendChatCommand("event");
        nextCommandAt = now + (long) (interval.number() * 1000.0);
    }
}
