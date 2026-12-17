package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;

public final class TrailsModule extends Module {
    public final ModeSetting color = addSetting(new ModeSetting(
            "Color", "Color of the 3D movement ribbon", "Aqua",
            "Aqua", "Purple", "Sunset", "Rainbow", "White"));
    public final NumberSetting lifetime = addSetting(new NumberSetting(
            "Lifetime", "How long trail segments stay visible", 2.5, 0.8, 6.0, 0.1));
    public final NumberSetting width = addSetting(new NumberSetting(
            "Width", "Width of the ribbon", 0.10, 0.03, 0.22, 0.01));

    public TrailsModule() {
        super("Trails", "Draws a continuous fading ribbon behind player movement", Category.VISUALS);
    }
}
