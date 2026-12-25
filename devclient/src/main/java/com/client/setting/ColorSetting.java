package com.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** ARGB color, typed as AARRGGBB hex. */
public final class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, int argb) { super(name, argb); }

    @Override
    public void parse(String input) { set(Integer.parseUnsignedInt(input.replace("#", ""), 16)); }

    @Override
    public JsonElement toJson() { return new JsonPrimitive(String.format("%08X", get())); }
}
