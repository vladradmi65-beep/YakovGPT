package com.yakovgpt.client.module.impl;

import com.yakovgpt.client.module.Category;
import com.yakovgpt.client.module.Module;
import com.yakovgpt.client.module.setting.BooleanSetting;
import com.yakovgpt.client.module.setting.ModeSetting;
import com.yakovgpt.client.module.setting.NumberSetting;

public final class SkyShaderModule extends Module {
    public final ModeSetting style = addSetting(new ModeSetting(
            "Style", "Sky atmosphere preset", "Aurora",
            "Aurora", "Nebula", "Sunset", "Dream"));
    public final NumberSetting intensity = addSetting(new NumberSetting(
            "Intensity", "Strength of the sky effect", 0.75, 0.15, 1.0, 0.05));
    public final NumberSetting speed = addSetting(new NumberSetting(
            "Speed", "Animation speed", 1.0, 0.2, 2.5, 0.1));
    public final BooleanSetting stars = addSetting(new BooleanSetting(
            "Stars", "Draw subtle animated stars", true));

    public SkyShaderModule() {
        super("SkyShader", "Animated atmospheric sky with aurora, nebula and sunset presets", Category.VISUALS);
    }
}
