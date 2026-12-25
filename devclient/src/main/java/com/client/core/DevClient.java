package com.client.core;

import com.client.event.EventBus;
import com.client.event.EventHandler;
import com.client.event.KeyPressEvent;
import com.client.event.TickEvent;
import com.client.gui.ClickGui;
import com.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;

public final class DevClient implements ClientModInitializer {
    public static final EventBus EVENTS = new EventBus();
    private static ModuleManager modules;
    private static ConfigManager config;
    private static CommandManager commands;
    private boolean openGui;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        config = new ConfigManager(modules);
        commands = new CommandManager(modules, config);
        config.load("default");
        EVENTS.register(this);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            modules.sync(isLocalWorld());
            if (client.player != null) EVENTS.post(new TickEvent());
            if (openGui) {
                openGui = false;
                client.gui.setScreen(new ClickGui(modules, config));
            }
        });
        // Returning false stops the message from being sent
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> !commands.handle(message));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save("default"));
    }

    /** True only in a singleplayer world that is not opened to LAN. */
    public static boolean isLocalWorld() {
        Minecraft mc = Minecraft.getInstance();
        IntegratedServer server = mc.getSingleplayerServer();
        return mc.player != null && mc.level != null && server != null && !server.isPublished();
    }

    @EventHandler
    private void onKey(KeyPressEvent event) {
        if (!isLocalWorld()) return;
        if (event.keyName().equals("key.keyboard.right.shift")) openGui = true;
        else modules.onKey(event.keyName());
    }
}
