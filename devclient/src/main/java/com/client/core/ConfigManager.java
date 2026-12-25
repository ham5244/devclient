package com.client.core;

import com.client.module.Module;
import com.client.module.ModuleManager;
import com.client.setting.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigManager {
    private static final Logger LOG = LoggerFactory.getLogger("devclient/config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path dir = FabricLoader.getInstance().getConfigDir().resolve("devclient");
    private final ModuleManager modules;
    /** GUI panel and HUD element positions, stored as {"id": {"x":..,"y":..}}. */
    private JsonObject layout = new JsonObject();

    public ConfigManager(ModuleManager modules) { this.modules = modules; }

    public JsonObject layout() { return layout; }

    private Path file(String name) {
        if (!name.matches("[A-Za-z0-9_-]{1,32}")) {
            throw new IllegalArgumentException("Use letters, numbers, _ or - (max 32)");
        }
        return dir.resolve(name + ".json");
    }

    public boolean save(String name) {
        JsonObject all = new JsonObject();
        for (Module m : modules.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("drawn", m.isDrawn());
            o.add("keybind", m.keybind().toJson());
            JsonObject settings = new JsonObject();
            for (Setting<?> s : m.settings()) settings.add(s.name(), s.toJson());
            o.add("settings", settings);
            all.add(m.name(), o);
        }
        JsonObject root = new JsonObject();
        root.add("modules", all);
        root.add("layout", layout);
        try {
            Files.createDirectories(dir);
            Path tmp = dir.resolve(name + ".tmp");
            Path target = file(name);
            Files.writeString(tmp, GSON.toJson(root));
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            LOG.error("Could not save {}", name, e);
            return false;
        }
    }

    public boolean load(String name) {
        Path path = file(name);
        if (!Files.exists(path)) return false;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            if (root.has("layout")) layout = root.getAsJsonObject("layout");
            JsonObject all = root.getAsJsonObject("modules");
            for (Module m : modules.all()) {
                JsonObject o = all.getAsJsonObject(m.name());
                if (o == null) continue;
                JsonObject settings = o.getAsJsonObject("settings");
                for (Setting<?> s : m.settings()) {
                    if (settings.has(s.name())) read(s, settings.get(s.name()));
                }
                read(m.keybind(), o.get("keybind"));
                m.setDrawn(o.get("drawn").getAsBoolean());
                m.setEnabled(o.get("enabled").getAsBoolean());
            }
            return true;
        } catch (IOException | RuntimeException e) {
            LOG.error("Could not load {}", name, e);
            return false;
        }
    }

    /** One bad value should not break the whole file. */
    private static void read(Setting<?> setting, JsonElement json) {
        try {
            setting.fromJson(json);
        } catch (RuntimeException e) {
            LOG.warn("Ignoring bad value for {}: {}", setting.name(), json);
        }
    }

    public List<String> list() {
        try (Stream<Path> files = Files.list(dir)) {
            return files.map(p -> p.getFileName().toString())
                    .filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5))
                    .sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }
}
