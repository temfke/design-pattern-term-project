package com.cse351.rpg.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Sends every published game event to all subscribed listeners.
 * Pattern: Observer, role: Subject.
 */
public class EventBus {

    private final List<GameEventListener> listeners = new ArrayList<>();

    public void subscribe(GameEventListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(GameEventListener listener) {
        listeners.remove(listener);
    }

    public void publish(GameEvent event) {
        for (GameEventListener listener : List.copyOf(listeners)) {
            listener.onEvent(event);
        }
    }
}
