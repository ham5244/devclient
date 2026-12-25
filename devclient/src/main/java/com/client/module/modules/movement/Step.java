package com.client.module.modules.movement;

import com.client.event.EventHandler;
import com.client.event.TickEvent;
import com.client.module.Category;
import com.client.module.Module;
import com.client.setting.NumberSetting;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Step extends Module {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("devclient", "step");
    private final NumberSetting height = add(new NumberSetting("Height", 1.0, 0.6, 3.0, 0.1));

    public Step() { super("Step", "Walk up taller blocks", Category.MOVEMENT); }

    @EventHandler
    private void onTick(TickEvent e) {
        AttributeInstance attr = mc.player.getAttribute(Attributes.STEP_HEIGHT);
        if (attr == null) return;
        // The modifier adds to the vanilla base of 0.6
        attr.addOrUpdateTransientModifier(new AttributeModifier(
                ID, height.get() - 0.6, AttributeModifier.Operation.ADD_VALUE));
    }

    @Override
    protected void onDisable() {
        if (mc.player == null) return;
        AttributeInstance attr = mc.player.getAttribute(Attributes.STEP_HEIGHT);
        if (attr != null) attr.removeModifier(ID);
    }
}
