package com.cse351.rpg.core;

/** Every kind of event that can be published on the {@link EventBus}. */
public enum EventType {
    BATTLE_STARTED,
    TURN_STARTED,
    ACTION_USED,
    DAMAGE_DEALT,
    HEALED,
    AP_CHANGED,
    STATUS_APPLIED,
    STATUS_EXPIRED,
    BUFF_APPLIED,
    BUFF_EXPIRED,
    UNIT_KNOCKED_OUT,
    UNIT_REVIVED,
    ITEM_USED,
    BATTLE_WON,
    BATTLE_LOST,
    XP_GAINED,
    LEVEL_UP,
    SKILL_UNLOCKED,
    LEVEL_CLEARED,
    ITEM_DROPPED,
    GAME_SAVED
}
