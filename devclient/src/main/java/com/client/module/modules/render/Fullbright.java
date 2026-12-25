package com.client.module.modules.render;

import com.client.event.EventHandler;
import com.client.event.TickEvent;
import com.client.module.Category;
import com.client.module.Module;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class Fullbright extends Module {
    private boolean added;

    public Fullbright() { super("Fullbright", "Client-side night vision", Category.RENDER); }

    @EventHandler
    private void onTick(TickEvent e) {
        if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                    MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
            added = true;
        }
    }

    @Override
    protected void onDisable() {
        // Only remove the effect if this module added it, not a real potion
        if (added && mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
        added = false;
    }
}
