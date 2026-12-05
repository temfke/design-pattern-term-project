package com.cse351.rpg.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnockedOutStateTest {

    @Test
    void shouldNotActWhenKnockedOut() {
        KnockedOutState state = new KnockedOutState();

        assertFalse(state.canAct());
        assertTrue(state.isKnockedOut());
    }

    @Test
    void shouldMakeUnitKnockedOutWhenSetEvenWithHpLeft() {
        FakeUnit unit = new FakeUnit();

        unit.setState(new KnockedOutState());

        assertTrue(unit.isKnockedOut());
    }

    @Test
    void shouldStayKnockedOutWhenTurnsPass() {
        FakeUnit unit = new FakeUnit();
        KnockedOutState state = new KnockedOutState();
        unit.setState(state);

        state.onTurnEnd(unit);
        state.onTurnEnd(unit);

        assertSame(state, unit.getState());
    }
}
