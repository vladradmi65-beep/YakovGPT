package com.yakovgpt.client.module.setting;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String description, String defaultValue, String... modes) {
        super(name, description, defaultValue);
        this.modes = List.of(modes);
        if (this.modes.isEmpty() || !this.modes.contains(defaultValue)) {
            throw new IllegalArgumentException("Default mode must be included in modes");
        }
    }

    public List<String> modes() { return modes; }
    public boolean is(String mode) { return value().equalsIgnoreCase(mode); }

    public void next() {
        int index = modes.indexOf(value());
        value(modes.get((index + 1) % modes.size()));
    }

    public void previous() {
        int index = modes.indexOf(value());
        value(modes.get((index - 1 + modes.size()) % modes.size()));
    }
}
