package com.cse351.rpg.combat;

import com.cse351.rpg.core.Affinity;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DamageCalculatorTest {

    private final DamageCalculator calculator = new DamageCalculator();
    private final Unit attacker = FakeUnit.hero("Knight", 10, 5, 10, 0);

    @Test
    void shouldSubtractHalfOfDefenseFromPower() {
        Unit target = FakeUnit.enemy("Goblin", 5, 5, 10, 10);

        assertEquals(15, calculator.calculate(attacker, target, DamageType.PHYSICAL, 20));
    }

    @Test
    void shouldMultiplyByOneAndAHalfWhenTargetIsWeak() {
        Unit target = withAffinity(DamageType.FIRE, Affinity.WEAK);

        assertEquals(30, calculator.calculate(attacker, target, DamageType.FIRE, 20));
    }

    @Test
    void shouldHalveDamageWhenTargetIsResistant() {
        Unit target = withAffinity(DamageType.ICE, Affinity.RESISTANT);

        assertEquals(10, calculator.calculate(attacker, target, DamageType.ICE, 20));
    }

    @Test
    void shouldIgnoreAffinityOfOtherDamageTypes() {
        Unit target = withAffinity(DamageType.FIRE, Affinity.WEAK);

        assertEquals(20, calculator.calculate(attacker, target, DamageType.ELECTRIC, 20));
    }

    @Test
    void shouldDealAtLeastOneWhenDefenseIsHigherThanPower() {
        Unit target = FakeUnit.enemy("Golem", 5, 5, 10, 100);

        assertEquals(1, calculator.calculate(attacker, target, DamageType.PHYSICAL, 20));
    }

    @Test
    void shouldDealNothingWhenPowerIsZero() {
        Unit target = FakeUnit.enemy("Goblin", 5, 5, 10, 0);

        assertEquals(0, calculator.calculate(attacker, target, DamageType.PHYSICAL, 0));
    }

    @Test
    void shouldApplyStatusesAfterAffinityWhenTargetHasStatuses() {
        Unit target = withAffinity(DamageType.FIRE, Affinity.WEAK);
        target.addStatus(new ScalingStatus(StatusKind.MARK, 2.0, false));
        target.addStatus(new ScalingStatus(StatusKind.SHIELD, 0.5, false));

        assertEquals(30, calculator.calculate(attacker, target, DamageType.FIRE, 20));
    }

    @Test
    void shouldSkipExpiredStatusesWhenCalculating() {
        Unit target = FakeUnit.enemy("Goblin", 5, 5, 10, 0);
        target.addStatus(new ScalingStatus(StatusKind.MARK, 2.0, true));

        assertEquals(20, calculator.calculate(attacker, target, DamageType.PHYSICAL, 20));
    }

    private static Unit withAffinity(DamageType type, Affinity affinity) {
        UnitType unitType = new UnitType("enemy.slime", "Slime", Map.of(StatType.VITALITY, 10), Map.of(),
                Map.of(type, affinity), List.of(), 10);
        return new FakeUnit("Slime", unitType);
    }

    /** A status that multiplies incoming damage, standing in for Mark and Shield. */
    private record ScalingStatus(StatusKind kind, double factor, boolean expired) implements StatusEffect {

        @Override
        public StatusKind getKind() {
            return kind;
        }

        @Override
        public int modifyIncomingDamage(int damage, DamageType type) {
            return (int) Math.round(damage * factor);
        }

        @Override
        public void onTurnStart(Unit owner, BattleContext ctx) {
        }

        @Override
        public void stackWith(StatusEffect other) {
        }

        @Override
        public boolean isExpired() {
            return expired;
        }
    }
}
