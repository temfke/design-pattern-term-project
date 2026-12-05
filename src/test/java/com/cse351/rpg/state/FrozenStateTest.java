package com.cse351.rpg.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

class FrozenStateTest {

    @Test
    void shouldNotActWhenFrozen() {
        FrozenState state = new FrozenState(2);

        assertFalse(state.canAct());
        assertFalse(state.isKnockedOut());
    }

    @Test
    void shouldStayFrozenWhenTurnsAreLeft() {
        FakeUnit unit = new FakeUnit();
        FrozenState state = new FrozenState(2);
        unit.setState(state);

        state.onTurnEnd(unit);

        assertSame(state, unit.getState());
        assertEquals(1, state.getTurnsLeft());
    }

    @Test
    void shouldReturnToNormalWhenTurnsRunOut() {
        FakeUnit unit = new FakeUnit();
        FrozenState state = new FrozenState(2);
        unit.setState(state);

        state.onTurnEnd(unit);
        state.onTurnEnd(unit);

        assertInstanceOf(NormalState.class, unit.getState());
    }

    @Test
    void shouldSkipAtLeastOneTurnWhenGivenZeroTurns() {
        FrozenState state = new FrozenState(0);

        assertEquals(1, state.getTurnsLeft());
    }
}
