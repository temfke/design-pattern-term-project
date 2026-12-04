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
        MarkStatus mark = new MarkStatus(0.25, 2);

        assertEquals(StatusKind.MARK, mark.getKind());
        assertEquals(125, mark.modifyIncomingDamage(100, DamageType.ICE));
    }

    @Test
    void shouldNeverLowerDamageWhenExtraIsNegative() {
        assertEquals(100, new MarkStatus(-0.5, 2).modifyIncomingDamage(100, DamageType.PHYSICAL));
    }

    @Test
    void shouldExpireWhenTurnsRunOut() {
        MarkStatus mark = new MarkStatus(0.25, 1);
        assertFalse(mark.isExpired());

        mark.onTurnStart(new FakeUnit(), new FakeBattleContext());

        assertTrue(mark.isExpired());
    }

    @Test
    void shouldKeepBiggerBonusAndLongerTurnsWhenStacked() {
        MarkStatus mark = new MarkStatus(0.5, 1);

        mark.stackWith(new MarkStatus(0.25, 3));

        assertEquals(0.5, mark.getExtraDamage());
        assertEquals(3, mark.getTurnsLeft());
    }
}
