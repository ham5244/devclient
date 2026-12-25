package com.client.module.modules.player;

import com.client.event.EventHandler;
import com.client.event.TickEvent;
import com.client.module.Category;
import com.client.module.Module;
import com.client.setting.BooleanSetting;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class AutoTool extends Module {
    private final BooleanSetting switchBack = add(new BooleanSetting("SwitchBack", true));
    private int previous = -1;

    public AutoTool() { super("AutoTool", "Picks the fastest hotbar tool", Category.PLAYER); }

    @EventHandler
    private void onTick(TickEvent e) {
        Inventory inv = mc.player.getInventory();
        if (!mc.options.keyAttack.isDown() || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) {
            if (previous != -1 && switchBack.get()) inv.setSelectedSlot(previous);
            previous = -1;
            return;
        }
        BlockState state = mc.level.getBlockState(hit.getBlockPos());
        int best = inv.getSelectedSlot();
        float bestSpeed = inv.getItem(best).getDestroySpeed(state);
        for (int slot = 0; slot < 9; slot++) {
            float speed = inv.getItem(slot).getDestroySpeed(state);
            if (speed > bestSpeed) {
                best = slot;
                bestSpeed = speed;
            }
        }
        if (best != inv.getSelectedSlot()) {
            if (previous == -1) previous = inv.getSelectedSlot();
            inv.setSelectedSlot(best);
        }
    }

    @Override
    protected void onDisable() { previous = -1; }
}
