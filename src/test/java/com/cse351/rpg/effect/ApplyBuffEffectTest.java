package com.cse351.rpg.effect;

import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplyBuffEffectTest {

    private final FakeUnit knight = FakeUnit.named("Knight");
    private final FakeUnit goblin = FakeUnit.named("Goblin");
    private final RecordingBattleContext ctx = new RecordingBattleContext(List.of(knight), List.of(goblin));

    @Test
    void shouldGiveBuffForTurnsWhenApplied() {
        new ApplyBuffEffect(BuffType.POWERFUL, 3).apply(knight, knight, ctx);

        assertEquals(Map.of(BuffType.POWERFUL, 3), knight.getBuffs());
    }

    @Test
    void shouldGiveDebuffToEnemyWhenApplied() {
        new ApplyBuffEffect(BuffType.DEFENCELESS, 2).apply(knight, goblin, ctx);

        assertEquals(Map.of(BuffType.DEFENCELESS, 2), goblin.getBuffs());
        assertTrue(knight.getBuffs().isEmpty());
    }

    @Test
    void shouldPublishBuffAppliedWhenApplied() {
        new ApplyBuffEffect(BuffType.POWERFUL, 3).apply(knight, knight, ctx);

        GameEvent event = ctx.singleEvent(EventType.BUFF_APPLIED);
        assertSame(knight, event.source());
        assertEquals(3, event.amount());
    }

    @Test
    void shouldKeepLongerDurationWhenReappliedShorter() {
        new ApplyBuffEffect(BuffType.POWERFUL, 3).apply(knight, knight, ctx);

        new ApplyBuffEffect(BuffType.POWERFUL, 1).apply(knight, knight, ctx);

        assertEquals(3, knight.getBuffs().get(BuffType.POWERFUL));
    }

    @Test
    void shouldDoNothingWhenTurnsIsZero() {
        new ApplyBuffEffect(BuffType.POWERFUL, 0).apply(knight, knight, ctx);

        assertTrue(knight.getBuffs().isEmpty());
        assertTrue(ctx.eventsOf(EventType.BUFF_APPLIED).isEmpty());
    }

    @Test
    void shouldNotBuffWhenTargetIsKnockedOut() {
        goblin.knockOut();

        new ApplyBuffEffect(BuffType.POWERLESS, 2).apply(knight, goblin, ctx);

        assertTrue(goblin.getBuffs().isEmpty());
        assertTrue(ctx.eventsOf(EventType.BUFF_APPLIED).isEmpty());
    }

    @Test
    void shouldRejectMissingBuffWhenCreated() {
        assertThrows(NullPointerException.class, () -> new ApplyBuffEffect(null, 2));
    }
}
