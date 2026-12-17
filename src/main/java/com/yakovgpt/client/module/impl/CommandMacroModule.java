package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.StringSetting;
import net.minecraft.client.MinecraftClient;

public final class CommandMacroModule extends Module {
    private final StringSetting command;

    public CommandMacroModule(String name, String defaultCommand) {
        super(name, "Sends a configurable server command once", Category.MISC);
        this.command = addSetting(new StringSetting(
                "Command", "Click and type to edit this macro", defaultCommand
        ));
    }

    @Override
    public void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        String value = command.value().trim();
        if (client.player != null && !value.isEmpty()) {
            if (value.startsWith("/")) value = value.substring(1);
            client.player.networkHandler.sendChatCommand(value);
        }
        setEnabled(false);
    }
}
