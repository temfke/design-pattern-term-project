package com.cse351.rpg.core;

/**
 * Something that happened in the game, sent through the {@link EventBus}.
 * Pattern: Observer, role: event data passed from Subject to Observer.
 *
 * @param type    what kind of event this is
 * @param message text the console can show to the player
 * @param source  the unit the event is about, may be null
 * @param amount  the number that goes with the event, such as damage dealt, HP healed,
 *                AP gained or XP gained; 0 when there is none
 */
public record GameEvent(EventType type, String message, Unit source, int amount) {
}
