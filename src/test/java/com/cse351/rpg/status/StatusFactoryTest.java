package com.cse351.rpg.status;

import com.cse351.rpg.core.StatusKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class StatusFactoryTest {

    private final StatusFactory factory = new StatusFactory();

    @Test
    void shouldCreateShieldWithReductionWhenKindIsShield() {
        ShieldStatus shield = assertInstanceOf(ShieldStatus.class, factory.create(StatusKind.SHIELD, 0.3, 2));

        assertEquals(0.3, shield.getReduction());
        assertEquals(2, shield.getTurnsLeft());
    }

    @Test
    void shouldCreateMarkWithExtraDamageWhenKindIsMark() {
        MarkStatus mark = assertInstanceOf(MarkStatus.class, factory.create(StatusKind.MARK, 0.25, 3));

        assertEquals(0.25, mark.getExtraDamage());
        assertFalse(mark.isExpired());
    }

    @Test
    void shouldCreateBurnWithStacksWhenKindIsBurn() {
        BurnStatus burn = assertInstanceOf(BurnStatus.class, factory.create(StatusKind.BURN, 1, 3));

        assertEquals(1, burn.getStacks());
        assertEquals(3, burn.getTurnsLeft());
    }

    @Test
    void shouldCreateNewObjectEachTime() {
        assertNotSame(factory.create(StatusKind.MARK, 0.25, 3), factory.create(StatusKind.MARK, 0.25, 3));
    }
}
