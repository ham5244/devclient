package com.client.event;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EventBus {
    private static final Logger LOG = LoggerFactory.getLogger("devclient/events");

    private record Listener(Object owner, Method method) {
    }

    private final Map<Class<?>, List<Listener>> listeners = new ConcurrentHashMap<>();

    public void register(Object owner) {
        unregister(owner); // never register twice
        for (Class<?> type = owner.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(EventHandler.class) || method.getParameterCount() != 1) continue;
                method.setAccessible(true);
                listeners.computeIfAbsent(method.getParameterTypes()[0], k -> new CopyOnWriteArrayList<>())
                        .add(new Listener(owner, method));
            }
        }
    }

    public void unregister(Object owner) {
        listeners.values().forEach(list -> list.removeIf(l -> l.owner() == owner));
    }

    public <T> T post(T event) {
        for (Listener l : listeners.getOrDefault(event.getClass(), List.of())) {
            try {
                l.method().invoke(l.owner(), event);
            } catch (ReflectiveOperationException e) {
                LOG.error("Listener {} failed", l.method(), e);
            }
        }
        return event;
    }
}
