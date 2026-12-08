package com.cse351.rpg.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.item.Equipment;

class EquipmentDecoratorTest {
    private final StatSource base = new BaseStats(Map.of(StatType.DEFENSE, 10, StatType.STRENGTH, 20));
    private final Equipment ironRing = new Equipment("equip.iron_ring", "Iron Ring", Map.of(StatType.DEFENSE, 5));
    private final Equipment guard = new Equipment("equip.guard_talisman", "Guard Talisman",
            Map.of(StatType.DEFENSE, 8));

    @Test
    void shouldAddBonusWhenEquipmentIsWrapped() {
        StatSource stats = new EquipmentDecorator(ironRing, base);

        assertEquals(15, stats.get(StatType.DEFENSE));
        assertEquals(20, stats.get(StatType.STRENGTH));
    }

    @Test
    void shouldStackBonusesWhenTwoItemsAreWrapped() {
        StatSource stats = new EquipmentDecorator(guard, new EquipmentDecorator(ironRing, base));

        assertEquals(23, stats.get(StatType.DEFENSE));
    }
}
