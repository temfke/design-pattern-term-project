package com.cse351.rpg.core;

/**
 * One choice a unit makes on its turn (attack, use a skill, use an item), packed as an
 * object. Battle only calls execute(ctx), whether the command came from the player or an AI.
 * Pattern: Command, role: Command.
 */
public interface BattleAction {

    /** Returns the text shown for this action, for example "Attack" or the skill's name. */
    String getName();

    /** Returns the unit that performs this action. */
    Unit getUser();

    /** Carries out the action in the current battle. */
    void execute(BattleContext ctx);
}
