package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;

public final class ChinaHatModule extends Module {
    public final ModeSetting color = addSetting(new ModeSetting(
            "Color", "Color of the 3D hat", "Sunset",
            "Aqua", "Purple", "Sunset", "Rainbow", "White"));
    public final NumberSetting radius = addSetting(new NumberSetting(
            "Radius", "Width of the hat brim", 0.72, 0.35, 1.15, 0.02));
    public final NumberSetting height = addSetting(new NumberSetting(
            "Height", "Height of the cone", 0.34, 0.12, 0.7, 0.02));

    public ChinaHatModule() {
        super("ChinaHat", "Draws a 3D conical hat above the player's head", Category.VISUALS);
    }
}
