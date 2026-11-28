package com.cse351.rpg.core;

import java.util.List;

/**
 * Something a unit can do on its turn, such as an attack or a skill.
 * Pattern: Strategy, role: Strategy.
 */
public interface Action {

    String getName();

    int getManaCost();

    TargetType getTargetType();

    /** Performs the action from the user on the given targets. */
    void execute(Unit user, List<Unit> targets, BattleContext ctx);
}
