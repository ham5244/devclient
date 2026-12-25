package com.client.setting;

import com.google.gson.JsonElement;

public abstract class Setting<T> {
    private final String name;
    protected T value;

    protected Setting(String name, T defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    public String name() { return name; }
    public T get() { return value; }
    public void set(T newValue) { value = newValue; }

    /** Parses command input. Throws IllegalArgumentException if invalid. */
    public abstract void parse(String input);
    public abstract JsonElement toJson();

    public void fromJson(JsonElement json) {
        parse(json.getAsString());
    }
}
