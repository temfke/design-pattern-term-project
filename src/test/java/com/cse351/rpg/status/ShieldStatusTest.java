package com.cse351.rpg.status;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatusKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShieldStatusTest {

    @Test
    void shouldCutDamageByReductionWhenHit() {
        ShieldStatus shield = new ShieldStatus(0.3, 2);

        assertEquals(StatusKind.SHIELD, shield.getKind());
        assertEquals(70, shield.modifyIncomingDamage(100, DamageType.PHYSICAL));
    }

    @Test
    void shouldNeverBlockMoreThanAllDamage() {
        assertEquals(0, new ShieldStatus(1.5, 2).modifyIncomingDamage(100, DamageType.FIRE));
    }

    @Test
    void shouldExpireWhenTurnsRunOut() {
        ShieldStatus shield = new ShieldStatus(0.3, 2);
        FakeUnit owner = new FakeUnit();
        FakeBattleContext ctx = new FakeBattleContext();

        shield.onTurnStart(owner, ctx);
        assertFalse(shield.isExpired());
        shield.onTurnStart(owner, ctx);

        assertTrue(shield.isExpired());
    }

    @Test
    void shouldKeepStrongerReductionAndLongerTurnsWhenStacked() {
        ShieldStatus shield = new ShieldStatus(0.3, 1);

        shield.stackWith(new ShieldStatus(0.2, 3));

        assertEquals(0.3, shield.getReduction());
        assertEquals(3, shield.getTurnsLeft());
    }

    @Test
    void shouldStackOntoActiveShieldWhenAddedToUnit() {
        FakeUnit owner = new FakeUnit();
        owner.addStatus(new ShieldStatus(0.2, 1));

        owner.addStatus(new ShieldStatus(0.5, 2));

        assertEquals(1, owner.getStatuses().size());
        assertEquals(0.5, ((ShieldStatus) owner.getStatuses().get(0)).getReduction());
    }
}
