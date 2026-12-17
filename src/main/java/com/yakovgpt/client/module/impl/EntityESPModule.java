package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.BooleanSetting;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;

public final class EntityESPModule extends Module {
    public final ModeSetting targets = addSetting(new ModeSetting(
            "Targets", "Which visible entities receive an outline", "All", "All", "Players", "Mobs"));
    public final NumberSetting range = addSetting(new NumberSetting(
            "Range", "Maximum outline distance", 32.0, 8.0, 64.0, 4.0));
    public final BooleanSetting visibleOnly = addSetting(new BooleanSetting(
            "Visible only", "Never outlines entities hidden behind blocks", true));

    public EntityESPModule() {
        super("EntityESP", "Outlines visible nearby players and hostile mobs", Category.VISUALS);
    }

    public boolean includesPlayer() {
        return targets.is("All") || targets.is("Players");
    }

    public boolean includesMob() {
        return targets.is("All") || targets.is("Mobs");
    }
}
