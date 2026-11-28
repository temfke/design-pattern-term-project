package com.cse351.rpg.core;

/**
 * Receives game events published on the {@link EventBus}.
 * Pattern: Observer, role: Observer.
 */
public interface GameEventListener {

    void onEvent(GameEvent event);
}
