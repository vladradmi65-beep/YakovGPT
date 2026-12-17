package com.yakovgpt.client.module.setting;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;
    private final double defaultValue;

    public NumberSetting(String name, String description, double defaultValue,
                         double min, double max, double step) {
        super(name, description, clamp(defaultValue, min, max));
        if (min >= max || step <= 0.0) {
            throw new IllegalArgumentException("Invalid number setting bounds or step");
        }
        this.min = min;
        this.max = max;
        this.step = step;
        this.defaultValue = clamp(defaultValue, min, max);
    }

    public double number() { return value(); }
    public double min() { return min; }
    public double max() { return max; }
    public double fraction() { return (number() - min) / (max - min); }

    public void set(double next) {
        double bounded = clamp(next, min, max);
        double stepped = min + Math.round((bounded - min) / step) * step;
        value(Math.max(min, Math.min(max, Math.round(stepped * 10000.0) / 10000.0)));
    }

    public void setFromFraction(double fraction) {
        set(min + (max - min) * Math.max(0.0, Math.min(1.0, fraction)));
    }

    public void reset() { set(defaultValue); }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
