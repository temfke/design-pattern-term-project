package com.cse351.rpg.core;

/**
 * One thing a skill or item does to a target, such as dealing damage or healing.
 * A skill is a list of effects, so a new skill is data, not a new class.
 * Pattern: Strategy, role: Strategy.
 */
public interface Effect {

    /** Applies this effect from the user to one target. */
    void apply(Unit user, Unit target, BattleContext ctx);
}
