package com.cse351.rpg.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;

class WeaponTest {
    private final Map<StatType, Integer> values = Map.of(StatType.STRENGTH, 10, StatType.INTELLIGENCE, 20);
    private final StatSource stats = stat -> values.getOrDefault(stat, 0);

    @Test
    void shouldAddScaledStrengthWhenComputingDamage() {
        Weapon sword = new Weapon("weapon.sword", "Sword", 5, Map.of(StatType.STRENGTH, ScalingGrade.A));

        // 5 + 10 * 1.2
        assertEquals(17, sword.computeDamage(stats));
    }

    @Test
    void shouldAddEveryGradedStatWhenComputingDamage() {
        Weapon staff = new Weapon("weapon.staff", "Staff", 5,
                Map.of(StatType.STRENGTH, ScalingGrade.A, StatType.INTELLIGENCE, ScalingGrade.B));

        // 5 + 10 * 1.2 + 20 * 0.6
        assertEquals(29, staff.computeDamage(stats));
    }

    @Test
    void shouldReturnBaseDamageWhenWeaponHasNoGrades() {
        assertEquals(5, new Weapon("weapon.stick", "Stick", 5, Map.of()).computeDamage(stats));
    }
}
