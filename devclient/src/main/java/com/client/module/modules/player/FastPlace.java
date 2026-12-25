package com.client.module.modules.player;

import com.client.event.EventHandler;
import com.client.event.TickEvent;
import com.client.mixin.MinecraftAccessor;
import com.client.module.Category;
import com.client.module.Module;
import com.client.setting.NumberSetting;

public final class FastPlace extends Module {
    private final NumberSetting delay = add(new NumberSetting("Delay", 0, 0, 4, 1));

    public FastPlace() { super("FastPlace", "Shortens the right-click cooldown", Category.PLAYER); }

    @EventHandler
    private void onTick(TickEvent e) {
        MinecraftAccessor access = (MinecraftAccessor) mc;
        if (access.devclient$getRightClickDelay() > delay.get()) {
            access.devclient$setRightClickDelay(delay.get().intValue());
        }
    }
}
