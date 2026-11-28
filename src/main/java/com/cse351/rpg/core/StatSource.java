package com.cse351.rpg.core;

/**
 * Anything that can report a unit's current value for a stat.
 * Pattern: Decorator, role: Component.
 */
public interface StatSource {

    /** Returns the current value of the given stat. */
    int get(StatType stat);
}
