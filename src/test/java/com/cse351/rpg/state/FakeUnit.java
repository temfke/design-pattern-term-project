package com.cse351.rpg.state;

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

/** A tiny Unit for state tests, with 100 max HP and no actions. */
class FakeUnit extends Unit {

    private static final UnitType TYPE = new UnitType("hero.fake", "Fake", Map.of(StatType.VITALITY, 10),
            Map.of(), Map.of(), List.of(), 10);

    FakeUnit() {
        super("Fake", TYPE, 1);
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
