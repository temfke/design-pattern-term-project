package com.cse351.rpg.core;

/**
 * Decides how a unit acts this turn: Normal, Frozen or KnockedOut. A unit has exactly one at a time.
 * Pattern: State, role: State.
 */
public interface UnitState {

    String getName();

    /** Returns true if the unit may take its turn. */
    boolean canAct();

    /** Returns true if the unit is knocked out and can only be targeted by revive effects. */
    boolean isKnockedOut();

    /** Called at the end of the owner's turn, for example to count down Frozen and go back to Normal. */
    void onTurnEnd(Unit owner);
}
