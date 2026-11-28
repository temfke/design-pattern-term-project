package com.cse351.rpg.core;

/**
 * Something that happened in the game, sent through the {@link EventBus}.
 * Pattern: Observer, role: event data passed from Subject to Observer.
 *
 * @param type    what kind of event this is
 * @param message text the console can show to the player
 * @param source  the unit that caused the event, may be null
 */
public record GameEvent(EventType type, String message, Unit source) {
}
