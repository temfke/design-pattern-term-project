package com.cse351.rpg.core;

/**
 * A condition that changes how a unit acts, such as Normal, Stunned or Frozen.
 * A unit has exactly one at a time.
 * Pattern: State, role: State.
 */
public interface Condition {

    String getName();

    /** Returns true if the unit may take its turn. */
    boolean canAct();

    /** Returns the damage after this condition has changed it. */
    int modifyIncomingDamage(int damage, DamageType type);

    /** Called at the end of the owner's turn, for example to switch back to Normal. */
    void onTurnEnd(Unit owner);
}
