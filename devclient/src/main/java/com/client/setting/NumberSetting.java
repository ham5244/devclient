package com.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting<Double> {
    private final double min, max, increment;

    public NumberSetting(String name, double def, double min, double max, double increment) {
        super(name, def);
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public double min() { return min; }
    public double max() { return max; }

    /** Clamps to the range and snaps to the increment. */
    @Override
    public void set(Double v) {
        if (!Double.isFinite(v)) throw new IllegalArgumentException("Not a finite number");
        double snapped = min + Math.round((v - min) / increment) * increment;
        value = Math.max(min, Math.min(max, snapped));
    }

    @Override
    public void parse(String input) { set(Double.parseDouble(input)); }

    @Override
    public JsonElement toJson() { return new JsonPrimitive(get()); }
}
