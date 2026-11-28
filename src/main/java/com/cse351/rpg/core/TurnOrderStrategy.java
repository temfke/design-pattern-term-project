package com.cse351.rpg.core;

import java.util.List;

/**
 * Decides the order in which units act in a round.
 * Pattern: Strategy, role: Strategy.
 */
public interface TurnOrderStrategy {

    /** Returns the units in the order they will act. */
    List<Unit> order(List<Unit> units);
}
