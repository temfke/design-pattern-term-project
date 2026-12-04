package com.cse351.rpg.status;

import com.cse351.rpg.core.Affinity;
import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitType;

import java.util.List;
import java.util.Map;

/** A tiny Unit for status tests: 100 max HP, 10 Defense and a chosen fire affinity. */
class FakeUnit extends Unit {

    FakeUnit(Affinity fireAffinity) {
        super("Fake", new UnitType("enemy.fake", "Fake", Map.of(StatType.VITALITY, 10, StatType.DEFENSE, 10),
                Map.of(), Map.of(DamageType.FIRE, fireAffinity), List.of(), 10), 1);
    }

    FakeUnit() {
        this(Affinity.NORMAL);
    }

    private FakeUnit(FakeUnit other) {
        super(other);
    }

    @Override
    public List<Skill> getSkills() {
        return List.of();
    }

    @Override
    public int getAttackPower(DamageType type) {
        return 0;
    }

    @Override
    public BattleAction decideAction(BattleContext ctx, PlayerInput input) {
        return null;
    }

    @Override
    protected StatSource buildStats() {
        Map<StatType, Integer> base = getType().statsAt(getLevel());
        return stat -> base.getOrDefault(stat, 0);
    }

    @Override
    public Unit copy() {
        return new FakeUnit(this);
    }
}
