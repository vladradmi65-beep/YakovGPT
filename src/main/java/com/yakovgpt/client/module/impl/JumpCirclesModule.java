package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;

public final class JumpCirclesModule extends Module {
    public final ModeSetting color = addSetting(new ModeSetting(
            "Color", "Color of the expanding jump ring", "Aqua",
            "Aqua", "Purple", "Sunset", "Rainbow", "White"));
    public final NumberSetting size = addSetting(new NumberSetting(
            "Size", "Maximum radius of the jump ring", 1.25, 0.4, 2.5, 0.05));
    public final NumberSetting duration = addSetting(new NumberSetting(
            "Duration", "Time the ring stays visible", 0.75, 0.25, 1.5, 0.05));

    public JumpCirclesModule() {
        super("JumpCircles", "Draws an expanding animated ring when you jump", Category.VISUALS);
    }
}
