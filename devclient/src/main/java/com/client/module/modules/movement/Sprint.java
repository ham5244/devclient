package com.client.module.modules.movement;

import com.client.event.EventHandler;
import com.client.event.TickEvent;
import com.client.module.Category;
import com.client.module.Module;
import net.minecraft.client.player.LocalPlayer;

public final class Sprint extends Module {
    public Sprint() { super("Sprint", "Sprints when moving forward", Category.MOVEMENT); }

    @EventHandler
    private void onTick(TickEvent e) {
        LocalPlayer p = mc.player;
        if (p.input.hasForwardImpulse() && !p.isShiftKeyDown() && !p.horizontalCollision
                && !p.isUsingItem()
                && (p.getFoodData().getFoodLevel() > 6 || p.getAbilities().mayfly)) {
            p.setSprinting(true);
        }
    }
}
