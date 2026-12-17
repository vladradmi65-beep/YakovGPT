package com.yakovgpt.client.module;

import com.yakovgpt.client.module.setting.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final boolean implemented;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int key;

    protected Module(String name, String description, Category category) {
        this(name, description, category, true);
    }

    protected Module(String name, String description, Category category, boolean implemented) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.implemented = implemented;
    }

    protected final <S extends Setting<?>> S addSetting(S setting) {
        settings.add(setting);
        return setting;
    }

    public final String name() { return name; }
    public final String description() { return description; }
    public final Category category() { return category; }
    public final boolean implemented() { return implemented; }
    public final List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }
    public final boolean enabled() { return enabled; }
    public final int key() { return key; }
    public final void setKey(int key) { this.key = key; }
    public final void toggle() { setEnabled(!enabled); }

    public final void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
