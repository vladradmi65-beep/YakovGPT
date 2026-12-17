package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;

public final class EntityESPModule extends Module {
    public final ModeSetting targets = addSetting(new ModeSetting(
            "Targets", "Which visible entities receive an outline", "All", "All", "Players", "Mobs"));
    public final NumberSetting range = addSetting(new NumberSetting(
            "Range", "Maximum visible-entity outline distance", 32.0, 8.0, 64.0, 4.0));

    public EntityESPModule() {
        super("EntityESP", "Outlines nearby players and hostile mobs that are in line of sight", Category.VISUALS);
    }

    public boolean includesPlayer() {
        return targets.is("All") || targets.is("Players");
    }

    public boolean includesMob() {
        return targets.is("All") || targets.is("Mobs");
    }
}
