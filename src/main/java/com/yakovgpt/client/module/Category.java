package com.yakovgpt.client.module;

public enum Category {
    COMBAT("Combat"), VISUALS("Visuals"), PLAYER("Player"), HUD("HUD"), MISC("Misc");
    private final String title;
    Category(String title) { this.title = title; }
    public String title() { return title; }
}
