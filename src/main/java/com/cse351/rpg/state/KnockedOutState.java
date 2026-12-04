package com.cse351.rpg.state;

import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitState;

/**
 * Unit is knocked out: it cannot act and only revive effects can target it. Battle puts a unit
 * at 0 HP in this state, and only ReviveEffect brings it back to NormalState.
 * Pattern: State, role: ConcreteState.
 */
public class KnockedOutState implements UnitState {

    private static final String NAME = "Knocked out";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public boolean canAct() {
        return false;
    }

    @Override
    public boolean isKnockedOut() {
        return true;
    }

    /** Turns passing never wake a knocked-out unit; only a revive does. */
    @Override
    public void onTurnEnd(Unit owner) {
        // Stays knocked out until ReviveEffect sets NormalState.
    }
}
