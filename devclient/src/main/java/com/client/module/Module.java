package com.client.module;

import com.client.core.DevClient;
import com.client.setting.KeybindSetting;
import com.client.setting.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * "enabled" is what you asked for; "active" is whether it is running now.
 * A module only runs inside a private singleplayer world.
 */
public abstract class Module {
    protected final Minecraft mc = Minecraft.getInstance();
    private final String name, description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private final KeybindSetting keybind = new KeybindSetting("Keybind");
    private boolean enabled, active;
    private boolean drawn = true;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean value) {
        enabled = value;
        sync(DevClient.isLocalWorld());
    }

    /** Starts or stops the module to match what is wanted and allowed. */
    public void sync(boolean allowed) {
        boolean shouldRun = enabled && allowed;
        if (shouldRun == active) return;
        active = shouldRun;
        if (shouldRun) {
            DevClient.EVENTS.register(this);
            onEnable();
        } else {
            DevClient.EVENTS.unregister(this);
            onDisable();
        }
    }

    protected void onEnable() { }
    /** May be called after leaving a world, so check mc.player for null. */
    protected void onDisable() { }

    public String name() { return name; }
    public String description() { return description; }
    public Category category() { return category; }
    public List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }
    public KeybindSetting keybind() { return keybind; }
    public boolean isEnabled() { return enabled; }
    public boolean isDrawn() { return drawn; }
    public void setDrawn(boolean value) { drawn = value; }
}
