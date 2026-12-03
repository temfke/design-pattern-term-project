package com.cse351.rpg.core;

/** Which units a skill or item can be aimed at. */
public enum TargetType {
    SINGLE_ENEMY,
    ALL_ENEMIES,
    SINGLE_ALLY,
    ALL_ALLIES,
    SELF,
    /** One ally that is knocked out, for revive effects. */
    KNOCKED_OUT_ALLY
}
