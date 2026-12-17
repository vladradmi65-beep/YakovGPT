package com.yakovgpt.client.module.setting;

public abstract class Setting<T> {
    private final String name;
    private final String description;
    private T value;

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.value = defaultValue;
    }

    public final String name() { return name; }
    public final String description() { return description; }
    public final T value() { return value; }
    protected final void value(T value) { this.value = value; }
}
