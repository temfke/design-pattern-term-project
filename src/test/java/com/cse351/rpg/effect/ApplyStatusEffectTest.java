package com.cse351.rpg.effect;

import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.status.BurnStatus;
import com.cse351.rpg.status.MarkStatus;
import com.cse351.rpg.status.ShieldStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplyStatusEffectTest {

    private final FakeUnit mage = FakeUnit.named("Mage");
    private final FakeUnit goblin = FakeUnit.named("Goblin");
    private final RecordingBattleContext ctx = new RecordingBattleContext(List.of(mage), List.of(goblin));

    @Test
    void shouldAddShieldWhenKindIsShield() {
        new ApplyStatusEffect(StatusKind.SHIELD, 0.5, 2).apply(mage, mage, ctx);

        ShieldStatus shield = assertInstanceOf(ShieldStatus.class, mage.getStatuses().get(0));
        assertEquals(0.5, shield.getReduction());
        assertEquals(2, shield.getTurnsLeft());
    }

    @Test
    void shouldAddMarkWhenKindIsMark() {
        new ApplyStatusEffect(StatusKind.MARK, 0.25, 0).apply(mage, goblin, ctx);

        MarkStatus mark = assertInstanceOf(MarkStatus.class, goblin.getStatuses().get(0));
        assertEquals(0.25, mark.getExtraDamage());
        assertTrue(goblin.hasStatus(StatusKind.MARK));
    }

    @Test
    void shouldAddBurnWithStacksWhenKindIsBurn() {
        new ApplyStatusEffect(StatusKind.BURN, 1, 3).apply(mage, goblin, ctx);

        BurnStatus burn = assertInstanceOf(BurnStatus.class, goblin.getStatuses().get(0));
        assertEquals(1, burn.getStacks());
        assertEquals(3, burn.getTurnsLeft());
    }

    @Test
    void shouldAddStackWhenBurnIsReapplied() {
        ApplyStatusEffect burn = new ApplyStatusEffect(StatusKind.BURN, 1, 3);

        burn.apply(mage, goblin, ctx);
        burn.apply(mage, goblin, ctx);

        assertEquals(1, goblin.getStatuses().size());
        assertEquals(2, ((BurnStatus) goblin.getStatuses().get(0)).getStacks());
    }

    @Test
    void shouldPublishStatusAppliedWhenApplied() {
        new ApplyStatusEffect(StatusKind.BURN, 1, 3).apply(mage, goblin, ctx);

        GameEvent event = ctx.singleEvent(EventType.STATUS_APPLIED);
        assertSame(goblin, event.source());
        assertEquals(3, event.amount());
    }

    @Test
    void shouldNotApplyWhenTargetIsKnockedOut() {
        goblin.knockOut();

        new ApplyStatusEffect(StatusKind.BURN, 1, 3).apply(mage, goblin, ctx);

        assertTrue(goblin.getStatuses().isEmpty());
        assertTrue(ctx.eventsOf(EventType.STATUS_APPLIED).isEmpty());
    }

    @Test
    void shouldRejectMissingKindWhenCreated() {
        assertThrows(NullPointerException.class, () -> new ApplyStatusEffect(null, 1, 3));
    }
}
