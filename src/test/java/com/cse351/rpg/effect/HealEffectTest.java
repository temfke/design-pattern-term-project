package com.cse351.rpg.effect;

import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HealEffectTest {

    private final FakeUnit cleric = FakeUnit.named("Cleric");
    private final FakeUnit knight = FakeUnit.named("Knight");
    private final RecordingBattleContext ctx = new RecordingBattleContext(List.of(cleric, knight), List.of());

    @Test
    void shouldHealShareOfMaxHpWhenTargetIsHurt() {
        knight.takeDamage(60);

        new HealEffect(0.4).apply(cleric, knight, ctx);

        assertEquals(80, knight.getCurrentHp());
    }

    @Test
    void shouldPublishHpActuallyRestoredWhenHealing() {
        knight.takeDamage(60);

        new HealEffect(0.4).apply(cleric, knight, ctx);

        GameEvent event = ctx.singleEvent(EventType.HEALED);
        assertSame(knight, event.source());
        assertEquals(40, event.amount());
    }

    @Test
    void shouldStopAtMaxHpWhenNearlyFull() {
        knight.takeDamage(10);

        new HealEffect(0.4).apply(cleric, knight, ctx);

        assertEquals(100, knight.getCurrentHp());
        assertEquals(10, ctx.singleEvent(EventType.HEALED).amount());
    }

    @Test
    void shouldReportZeroWhenTargetIsAtFullHp() {
        new HealEffect(0.4).apply(cleric, knight, ctx);

        assertEquals(100, knight.getCurrentHp());
        assertEquals(0, ctx.singleEvent(EventType.HEALED).amount());
    }

    @Test
    void shouldNotHealWhenTargetIsKnockedOut() {
        knight.knockOut();

        new HealEffect(0.4).apply(cleric, knight, ctx);

        assertEquals(0, knight.getCurrentHp());
        assertTrue(ctx.eventsOf(EventType.HEALED).isEmpty());
    }

    @Test
    void shouldHealNothingWhenPercentIsNegative() {
        knight.takeDamage(60);

        new HealEffect(-0.4).apply(cleric, knight, ctx);

        assertEquals(40, knight.getCurrentHp());
    }
}
