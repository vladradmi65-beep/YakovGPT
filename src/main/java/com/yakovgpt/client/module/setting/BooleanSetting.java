package com.yakovgpt.client.module.setting;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public boolean enabled() { return value(); }
    public void set(boolean enabled) { value(enabled); }
    public void toggle() { set(!enabled()); }
}
