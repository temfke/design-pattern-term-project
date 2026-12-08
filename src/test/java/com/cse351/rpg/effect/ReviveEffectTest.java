package com.cse351.rpg.effect;

import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.UnitState;
import com.cse351.rpg.state.NormalState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReviveEffectTest {

    private final FakeUnit cleric = FakeUnit.named("Cleric");
    private final FakeUnit knight = FakeUnit.named("Knight");
    private final RecordingBattleContext ctx = new RecordingBattleContext(List.of(cleric, knight), List.of());

    @Test
    void shouldReviveWithShareOfMaxHpWhenTargetIsKnockedOut() {
        knight.knockOut();

        new ReviveEffect(0.3).apply(cleric, knight, ctx);

        assertEquals(30, knight.getCurrentHp());
        assertFalse(knight.isKnockedOut());
    }

    @Test
    void shouldSetNormalStateWhenReviving() {
        knight.knockOut();

        new ReviveEffect(0.3).apply(cleric, knight, ctx);

        assertInstanceOf(NormalState.class, knight.getState());
        assertTrue(knight.getState().canAct());
    }

    @Test
    void shouldPublishUnitRevivedWhenReviving() {
        knight.knockOut();

        new ReviveEffect(0.3).apply(cleric, knight, ctx);

        GameEvent event = ctx.singleEvent(EventType.UNIT_REVIVED);
        assertSame(knight, event.source());
        assertEquals(30, event.amount());
    }

    @Test
    void shouldDoNothingWhenTargetIsStanding() {
        knight.takeDamage(50);
        UnitState before = knight.getState();

        new ReviveEffect(0.3).apply(cleric, knight, ctx);

        assertEquals(50, knight.getCurrentHp());
        assertSame(before, knight.getState());
        assertTrue(ctx.eventsOf(EventType.UNIT_REVIVED).isEmpty());
    }

    @Test
    void shouldReviveWithOneHpWhenPercentIsZero() {
        knight.knockOut();

        new ReviveEffect(0.0).apply(cleric, knight, ctx);

        assertEquals(1, knight.getCurrentHp());
        assertFalse(knight.isKnockedOut());
    }
}
