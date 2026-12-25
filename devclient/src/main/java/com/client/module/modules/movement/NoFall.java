package com.client.module.modules.movement;

import com.client.event.EventHandler;
import com.client.event.TickEvent;
import com.client.module.Category;
import com.client.module.Module;
import java.util.UUID;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;

public final class NoFall extends Module {
    public NoFall() { super("NoFall", "Resets fall distance", Category.MOVEMENT); }

    @EventHandler
    private void onTick(TickEvent e) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null) return;
        UUID id = mc.player.getUUID();
        // Fall damage is decided by the integrated server, so reset it on its own thread
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player != null) player.resetFallDistance();
        });
    }
}
