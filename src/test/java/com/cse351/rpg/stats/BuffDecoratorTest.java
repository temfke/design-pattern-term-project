package com.cse351.rpg.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;

class BuffDecoratorTest {
    private final StatSource base = new BaseStats(Map.of(StatType.STRENGTH, 20, StatType.DEFENSE, 10));

    @Test
    void shouldMultiplyStrengthWhenPowerful() {
        assertEquals(26, new BuffDecorator(BuffType.POWERFUL, base).get(StatType.STRENGTH));
    }

    @Test
    void shouldNotChangeDefenseWhenPowerful() {
        assertEquals(10, new BuffDecorator(BuffType.POWERFUL, base).get(StatType.DEFENSE));
    }

    @Test
    void shouldHalveDefenseWhenDefenceless() {
        assertEquals(5, new BuffDecorator(BuffType.DEFENCELESS, base).get(StatType.DEFENSE));
    }
}
