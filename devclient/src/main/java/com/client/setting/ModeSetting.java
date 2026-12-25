package com.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String def, String... modes) {
        super(name, def);
        this.modes = List.of(modes);
    }

    public void cycle() { value = modes.get((modes.indexOf(value) + 1) % modes.size()); }

    @Override
    public void parse(String input) {
        value = modes.stream().filter(m -> m.equalsIgnoreCase(input)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Modes: " + String.join(", ", modes)));
    }

    @Override
    public JsonElement toJson() { return new JsonPrimitive(get()); }
}
