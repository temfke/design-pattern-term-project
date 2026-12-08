package com.cse351.rpg.effect;

import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.state.FrozenState;
import com.cse351.rpg.state.KnockedOutState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FreezeEffectTest {

    private final FakeUnit mage = FakeUnit.named("Mage");
    private final FakeUnit goblin = FakeUnit.named("Goblin");
    private final RecordingBattleContext ctx = new RecordingBattleContext(List.of(mage), List.of(goblin));

    @Test
    void shouldSetFrozenStateWhenApplied() {
        new FreezeEffect(2).apply(mage, goblin, ctx);

        FrozenState frozen = assertInstanceOf(FrozenState.class, goblin.getState());
        assertEquals(2, frozen.getTurnsLeft());
        assertFalse(goblin.getState().canAct());
    }

    @Test
    void shouldPublishFreezeWhenApplied() {
        new FreezeEffect(2).apply(mage, goblin, ctx);

        GameEvent event = ctx.singleEvent(EventType.STATUS_APPLIED);
        assertSame(goblin, event.source());
        assertEquals(2, event.amount());
    }

    @Test
    void shouldFreezeForOneTurnWhenTurnsIsZero() {
        new FreezeEffect(0).apply(mage, goblin, ctx);

        assertEquals(1, ((FrozenState) goblin.getState()).getTurnsLeft());
        assertEquals(1, ctx.singleEvent(EventType.STATUS_APPLIED).amount());
    }

    @Test
    void shouldRestartCountWhenFrozenAgain() {
        FreezeEffect freeze = new FreezeEffect(2);
        freeze.apply(mage, goblin, ctx);
        goblin.getState().onTurnEnd(goblin);

        freeze.apply(mage, goblin, ctx);

        assertEquals(2, ((FrozenState) goblin.getState()).getTurnsLeft());
    }

    @Test
    void shouldNotFreezeWhenTargetIsKnockedOut() {
        goblin.knockOut();

        new FreezeEffect(2).apply(mage, goblin, ctx);

        assertInstanceOf(KnockedOutState.class, goblin.getState());
        assertTrue(ctx.eventsOf(EventType.STATUS_APPLIED).isEmpty());
    }
}
