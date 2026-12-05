package com.cse351.rpg.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NormalStateTest {

    @Test
    void shouldActWhenNormal() {
        NormalState state = new NormalState();

        assertTrue(state.canAct());
        assertFalse(state.isKnockedOut());
    }

    @Test
    void shouldStayNormalWhenTurnEnds() {
        FakeUnit unit = new FakeUnit();
        NormalState state = new NormalState();
        unit.setState(state);

        state.onTurnEnd(unit);

        assertSame(state, unit.getState());
    }
}
