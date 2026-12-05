package com.cse351.rpg.effect;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DamageEffectTest {

    private final FakeUnit knight = FakeUnit.named("Knight");
    private final FakeUnit goblin = FakeUnit.weakTo("Goblin", DamageType.FIRE);
    private final RecordingBattleContext ctx = new RecordingBattleContext(List.of(knight), List.of(goblin));

    @Test
    void shouldDealAttackPowerTimesMultiplierWhenTargetIsNormal() {
        new DamageEffect(DamageType.PHYSICAL, 1.5).apply(knight, goblin, ctx);

        assertEquals(70, goblin.getCurrentHp());
    }

    @Test
    void shouldDealMoreDamageWhenTargetIsWeakToType() {
        new DamageEffect(DamageType.FIRE, 1.0).apply(knight, goblin, ctx);

        assertEquals(70, goblin.getCurrentHp());
    }

    @Test
    void shouldPublishDamageDealtWhenHitting() {
        new DamageEffect(DamageType.PHYSICAL, 1.0).apply(knight, goblin, ctx);

        GameEvent event = ctx.singleEvent(EventType.DAMAGE_DEALT);
        assertSame(goblin, event.source());
        assertEquals(20, event.amount());
    }

    @Test
    void shouldNotHitWhenTargetIsKnockedOut() {
        goblin.knockOut();

        new DamageEffect(DamageType.PHYSICAL, 1.0).apply(knight, goblin, ctx);

        assertEquals(0, goblin.getCurrentHp());
        assertTrue(ctx.eventsOf(EventType.DAMAGE_DEALT).isEmpty());
    }

    @Test
    void shouldDealNoDamageWhenMultiplierIsNegative() {
        new DamageEffect(DamageType.PHYSICAL, -1.0).apply(knight, goblin, ctx);

        assertEquals(100, goblin.getCurrentHp());
    }

    @Test
    void shouldRejectMissingDamageTypeWhenCreated() {
        assertThrows(NullPointerException.class, () -> new DamageEffect(null, 1.0));
    }
}
