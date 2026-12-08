package com.cse351.rpg.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.StatType;

class BaseStatsTest {

    @Test
    void shouldReturnZeroWhenStatIsMissing() {
        assertEquals(0, new BaseStats(Map.of()).get(StatType.DEXTERITY));
    }

    @Test
    void shouldNotChangeWhenCallerMapChanges() {
        Map<StatType, Integer> values = new HashMap<>(Map.of(StatType.STRENGTH, 20));
        BaseStats stats = new BaseStats(values);

        values.put(StatType.STRENGTH, 99);

        assertEquals(20, stats.get(StatType.STRENGTH));
    }
}
