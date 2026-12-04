package com.cse351.rpg.state;

import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitState;

/**
 * Unit is frozen and skips its turns. Each of its turn ends counts down one turn, and when none
 * are left the unit goes back to NormalState. FreezeEffect puts a unit in this state.
 * Pattern: State, role: ConcreteState.
 */
public class FrozenState implements UnitState {

    private static final String NAME = "Frozen";
    /** A freeze always skips at least one turn. */
    private static final int MIN_TURNS = 1;

    private int turnsLeft;

    /** @param turns how many of the unit's turns it skips, at least 1 */
    public FrozenState(int turns) {
        this.turnsLeft = Math.max(MIN_TURNS, turns);
    }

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
        return false;
    }

    /** Counts down one turn and thaws the owner back to NormalState when none are left. */
    @Override
    public void onTurnEnd(Unit owner) {
        turnsLeft--;
        if (turnsLeft <= 0) {
            owner.setState(new NormalState());
        }
    }

    /** Returns how many more turns the unit stays frozen. */
    public int getTurnsLeft() {
        return turnsLeft;
    }
}
