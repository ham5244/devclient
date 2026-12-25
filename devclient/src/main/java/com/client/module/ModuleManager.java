package com.client.module;

import com.client.module.modules.combat.*;
import com.client.module.modules.movement.*;
import com.client.module.modules.player.*;
import com.client.module.modules.render.*;
import java.util.List;
import java.util.Optional;

public final class ModuleManager {
    private final List<Module> modules = List.of(
            new Sprint(), new Step(), new Flight(), new NoFall(),
            new Fullbright(),
            new AutoMace(),
            new FastPlace(), new AutoTool());

    public List<Module> all() { return modules; }

    public List<Module> in(Category category) {
        return modules.stream().filter(m -> m.category() == category).toList();
    }

    public Optional<Module> find(String name) {
        return modules.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst();
    }

    public void sync(boolean allowed) {
        modules.forEach(m -> m.sync(allowed));
    }

    public void onKey(String keyName) {
        modules.stream().filter(m -> m.keybind().get().equals(keyName)).forEach(Module::toggle);
    }
}
