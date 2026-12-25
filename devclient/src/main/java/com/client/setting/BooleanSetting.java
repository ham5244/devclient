package com.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean def) { super(name, def); }

    @Override
    public void parse(String input) {
        if (input.equalsIgnoreCase("true") || input.equalsIgnoreCase("on")) set(true);
        else if (input.equalsIgnoreCase("false") || input.equalsIgnoreCase("off")) set(false);
        else throw new IllegalArgumentException("Use on or off");
    }

    @Override
    public JsonElement toJson() { return new JsonPrimitive(get()); }
}
