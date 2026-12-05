package com.cse351.rpg.state;

import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitState;

/**
 * Unit is standing and acts on its turn as usual. Every unit starts a battle in this state.
 * Pattern: State, role: ConcreteState.
 */
public class NormalState implements UnitState {

    private static final String NAME = "Normal";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public boolean canAct() {
        return true;
    }

    @Override
    public boolean isKnockedOut() {
        return false;
    }

    /** Nothing changes at the end of a normal turn. */
    @Override
    public void onTurnEnd(Unit owner) {
        // A normal unit stays normal.
    }
}
