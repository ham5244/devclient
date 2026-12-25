package com.client.module.modules.movement;

import com.client.event.EventHandler;
import com.client.event.TickEvent;
import com.client.module.Category;
import com.client.module.Module;
import com.client.setting.NumberSetting;
import net.minecraft.world.entity.player.Abilities;

public final class Flight extends Module {
    private final NumberSetting speed = add(new NumberSetting("Speed", 1.0, 0.5, 5.0, 0.25));

    public Flight() { super("Flight", "Creative-style flight", Category.MOVEMENT); }

    @EventHandler
    private void onTick(TickEvent e) {
        Abilities a = mc.player.getAbilities();
        a.mayfly = true;
        a.flying = true;
        a.setFlyingSpeed((float) (0.05 * speed.get()));
    }

    @Override
    protected void onDisable() {
        if (mc.player == null) return;
        Abilities a = mc.player.getAbilities();
        a.setFlyingSpeed(0.05f);
        if (!mc.player.isCreative() && !mc.player.isSpectator()) {
            a.mayfly = false;
            a.flying = false;
        }
    }
}
