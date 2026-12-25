package com.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;

/** Stores a Minecraft key name such as "key.keyboard.r"; empty means unbound. */
public final class KeybindSetting extends Setting<String> {
    public KeybindSetting(String name) { super(name, ""); }

    @Override
    public void parse(String input) {
        String s = input.toLowerCase(Locale.ROOT);
        if (s.isEmpty() || s.equals("none")) {
            set("");
            return;
        }
        if (!s.startsWith("key.")) s = "key.keyboard." + s;
        set(InputConstants.getKey(s).getName()); // throws on unknown keys
    }

    @Override
    public JsonElement toJson() { return new JsonPrimitive(get()); }
}
