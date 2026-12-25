package com.client.module.modules.combat;

import com.client.event.EventHandler;
import com.client.event.TickEvent;
import com.client.module.Category;
import com.client.module.Module;
import com.client.setting.NumberSetting;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public final class AutoMace extends Module {
    private final NumberSetting minFall = add(new NumberSetting("MinFall", 1.5, 1.5, 20, 0.5));
    private int previous = -1;

    public AutoMace() {
        super("AutoMace", "Holds your mace when falling onto a mob", Category.SPEAR_MACE);
    }

    @EventHandler
    private void onTick(TickEvent e) {
        Inventory inv = mc.player.getInventory();
        if (mc.player.onGround()) {
            if (previous != -1) inv.setSelectedSlot(previous);
            previous = -1;
            return;
        }
        if (mc.player.fallDistance < minFall.get()
                || !(mc.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity)) return;
        for (int slot = 0; slot < 9; slot++) {
            if (inv.getItem(slot).is(Items.MACE) && slot != inv.getSelectedSlot()) {
                if (previous == -1) previous = inv.getSelectedSlot();
                inv.setSelectedSlot(slot);
                return;
            }
        }
    }

    @Override
    protected void onDisable() { previous = -1; }
}
