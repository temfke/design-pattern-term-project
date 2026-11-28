package com.cse351.rpg.core;

/** Every kind of event that can be published on the {@link EventBus}. */
public enum EventType {
    TURN_STARTED,
    DAMAGE_DEALT,
    CONDITION_CHANGED,
    EFFECT_APPLIED,
    BUFF_EXPIRED,
    UNIT_DEFEATED,
    BATTLE_WON,
    BATTLE_LOST,
    LEVEL_CLEARED,
    HERO_STRONGER,
    SKILL_UNLOCKED,
    ITEM_DROPPED,
    GAME_SAVED
}
