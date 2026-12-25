package com.client.core;

import com.client.module.Module;
import com.client.module.ModuleManager;
import com.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class CommandManager {
    private final ModuleManager modules;
    private final ConfigManager config;
    private String prefix = ".";

    public CommandManager(ModuleManager modules, ConfigManager config) {
        this.modules = modules;
        this.config = config;
    }

    /** @return true if the message was a command and must not be sent */
    public boolean handle(String message) {
        // Outside a local world the mod leaves chat completely alone
        if (!DevClient.isLocalWorld() || !message.startsWith(prefix)) return false;
        String[] args = message.substring(prefix.length()).trim().split("\\s+");
        try {
            run(args);
        } catch (IllegalArgumentException e) {
            say(e.getMessage());
        }
        return true;
    }

    private void run(String[] a) {
        switch (a[0].toLowerCase()) {
            case "toggle", "t" -> {
                need(a, 2);
                Module m = module(a[1]);
                m.toggle();
                say(m.name() + (m.isEnabled() ? " enabled" : " disabled"));
            }
            case "bind" -> {
                need(a, 3);
                Module m = module(a[1]);
                m.keybind().parse(a[2]);
                say(m.name() + " bound to " + (m.keybind().get().isEmpty() ? "nothing" : m.keybind().get()));
            }
            case "set" -> {
                need(a, 4);
                Module m = module(a[1]);
                Setting<?> s = m.settings().stream()
                        .filter(x -> x.name().equalsIgnoreCase(a[2])).findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("No setting " + a[2]));
                s.parse(a[3]);
                say(m.name() + " " + s.name() + " = " + s.toJson().getAsString());
            }
            case "config" -> {
                need(a, 2);
                if (a[1].equalsIgnoreCase("list")) {
                    say("Configs: " + String.join(", ", config.list()));
                    return;
                }
                need(a, 3);
                boolean ok = switch (a[1].toLowerCase()) {
                    case "save" -> config.save(a[2]);
                    case "load" -> config.load(a[2]);
                    default -> throw new IllegalArgumentException("Use save, load or list");
                };
                say(ok ? "Done: " + a[1] + " " + a[2] : "Failed, see the log");
            }
            case "prefix" -> {
                need(a, 2);
                if (a[1].startsWith("/")) throw new IllegalArgumentException("/ is reserved");
                prefix = a[1];
                say("Prefix is now " + prefix + " (until restart)");
            }
            case "help" -> {
                say("toggle|t <module>, bind <module> <key|none>, set <module> <setting> <value>");
                say("config save|load <name>, config list, prefix <text>");
                say("Modules: " + String.join(", ", modules.all().stream().map(Module::name).toList()));
            }
            default -> say("Unknown command. Try " + prefix + "help");
        }
    }

    private static void need(String[] a, int n) {
        if (a.length < n) throw new IllegalArgumentException("Missing arguments, see help");
    }

    private Module module(String name) {
        return modules.find(name).orElseThrow(() -> new IllegalArgumentException("No module " + name));
    }

    private static void say(String text) {
        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[Dev] " + text));
    }
}
