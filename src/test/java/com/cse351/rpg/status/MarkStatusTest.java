package com.cse351.rpg.status;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatusKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkStatusTest {

    @Test
    void shouldRaiseDamageByExtraWhenHit() {
        MarkStatus mark = new MarkStatus(0.25);

        assertEquals(StatusKind.MARK, mark.getKind());
        assertEquals(125, mark.modifyIncomingDamage(100, DamageType.ICE));
    }

    @Test
    void shouldPopWhenFirstHitLands() {
        MarkStatus mark = new MarkStatus(0.25);

        mark.modifyIncomingDamage(100, DamageType.PHYSICAL);

        assertTrue(mark.isExpired());
        assertEquals(100, mark.modifyIncomingDamage(100, DamageType.PHYSICAL));
    }

    @Test
    void shouldNeverLowerDamageWhenExtraIsNegative() {
        assertEquals(100, new MarkStatus(-0.5).modifyIncomingDamage(100, DamageType.PHYSICAL));
    }

    @Test
    void shouldStayWhenTurnsPassWithoutHit() {
        MarkStatus mark = new MarkStatus(0.25);
        FakeUnit owner = new FakeUnit();
        FakeBattleContext ctx = new FakeBattleContext();

        for (int turn = 0; turn < 10; turn++) {
            mark.onTurnStart(owner, ctx);
        }

        assertFalse(mark.isExpired());
    }

    @Test
    void shouldKeepOnlyOneMarkWhenReappliedWhileActive() {
        FakeUnit owner = new FakeUnit();
        MarkStatus first = new MarkStatus(0.25);
        owner.addStatus(first);

        owner.addStatus(new MarkStatus(0.5));

        assertEquals(1, owner.getStatuses().size());
        assertEquals(0.25, first.getExtraDamage());
    }

    @Test
    void shouldMarkAgainWhenReappliedAfterPopping() {
        FakeUnit owner = new FakeUnit();
        MarkStatus first = new MarkStatus(0.25);
        owner.addStatus(first);
        first.modifyIncomingDamage(100, DamageType.PHYSICAL);
        assertFalse(owner.hasStatus(StatusKind.MARK));

        owner.addStatus(new MarkStatus(0.5));

        assertTrue(owner.hasStatus(StatusKind.MARK));
        assertEquals(1, owner.getStatuses().size());
        assertEquals(150, first.modifyIncomingDamage(100, DamageType.PHYSICAL));
    }
}
