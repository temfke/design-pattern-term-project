package com.cse351.rpg.hero;

import java.util.List;
import java.util.Map;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitType;

/** A tiny non-hero Unit that stands in for an enemy in the hero tests. */
class FakeUnit extends Unit {

    FakeUnit(String name) {
        super(name, new UnitType("fake.enemy", name, Map.of(StatType.VITALITY, 10), Map.of(), Map.of(),
                List.of(), 10), 1);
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
        return new FakeUnit(getName());
    }
}
