package com.yakovgpt.client.module.setting;

public final class StringSetting extends Setting<String> {
    public StringSetting(String name, String description, String defaultValue) {
        super(name, description, defaultValue);
    }

    public void set(String value) {
        value(value == null ? "" : value);
    }

    public void append(char character) {
        set(value() + character);
    }

    public void backspace() {
        String current = value();
        if (!current.isEmpty()) set(current.substring(0, current.length() - 1));
    }
}
