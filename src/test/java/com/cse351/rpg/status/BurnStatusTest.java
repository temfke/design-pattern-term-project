package com.cse351.rpg.status;

import com.cse351.rpg.core.Affinity;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.StatusKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BurnStatusTest {

    private final FakeBattleContext ctx = new FakeBattleContext();

    @Test
    void shouldDealFivePercentOfMaxHpPerStackWhenTurnStarts() {
        FakeUnit owner = new FakeUnit();
        BurnStatus burn = new BurnStatus(2, 3);

        burn.onTurnStart(owner, ctx);

        assertEquals(StatusKind.BURN, burn.getKind());
        assertEquals(90, owner.getCurrentHp());
    }

    @Test
    void shouldPublishDamageDealtWhenBurning() {
        FakeUnit owner = new FakeUnit();

        new BurnStatus(1, 3).onTurnStart(owner, ctx);

        GameEvent event = ctx.getEvents().get(0);
        assertEquals(EventType.DAMAGE_DEALT, event.type());
        assertSame(owner, event.source());
        assertEquals(5, event.amount());
    }

    @Test
    void shouldTakeMoreWhenOwnerIsWeakToFire() {
        FakeUnit owner = new FakeUnit(Affinity.WEAK);

        new BurnStatus(2, 3).onTurnStart(owner, ctx);

        assertEquals(85, owner.getCurrentHp());
    }

    @Test
    void shouldBeLoweredByShieldWhenOwnerIsShielded() {
        FakeUnit owner = new FakeUnit();
        BurnStatus burn = new BurnStatus(2, 3);
        owner.addStatus(new ShieldStatus(0.5, 2));
        owner.addStatus(burn);

        burn.onTurnStart(owner, ctx);

        assertEquals(95, owner.getCurrentHp());
    }

    @Test
    void shouldNotUseOrPopMarkWhenBurning() {
        FakeUnit owner = new FakeUnit();
        BurnStatus burn = new BurnStatus(2, 3);
        owner.addStatus(new MarkStatus(0.5));
        owner.addStatus(burn);

        burn.onTurnStart(owner, ctx);

        assertEquals(90, owner.getCurrentHp());
        assertTrue(owner.hasStatus(StatusKind.MARK));
    }

    @Test
    void shouldExpireAfterItsTurns() {
        FakeUnit owner = new FakeUnit();
        BurnStatus burn = new BurnStatus(1, 3);

        burn.onTurnStart(owner, ctx);
        burn.onTurnStart(owner, ctx);
        assertFalse(burn.isExpired());
        burn.onTurnStart(owner, ctx);

        assertTrue(burn.isExpired());
        assertEquals(85, owner.getCurrentHp());
    }

    @Test
    void shouldAddStackAndResetTurnsWhenReapplied() {
        FakeUnit owner = new FakeUnit();
        BurnStatus burn = new BurnStatus(1, 3);
        burn.onTurnStart(owner, ctx);

        burn.stackWith(new BurnStatus(1, 3));

        assertEquals(2, burn.getStacks());
        assertEquals(3, burn.getTurnsLeft());
    }

    @Test
    void shouldNotGoAboveMaxStacksWhenReapplied() {
        BurnStatus burn = new BurnStatus(BurnStatus.MAX_STACKS, 3);

        burn.stackWith(new BurnStatus(1, 3));

        assertEquals(BurnStatus.MAX_STACKS, burn.getStacks());
    }

    @Test
    void shouldNotBurnWhenOwnerIsKnockedOut() {
        FakeUnit owner = new FakeUnit();
        owner.takeDamage(owner.getMaxHp());

        new BurnStatus(1, 3).onTurnStart(owner, ctx);

        assertTrue(ctx.getEvents().isEmpty());
    }

    @Test
    void shouldLeaveOtherDamageUnchanged() {
        assertEquals(40, new BurnStatus(3, 3).modifyIncomingDamage(40, DamageType.PHYSICAL));
    }
}
