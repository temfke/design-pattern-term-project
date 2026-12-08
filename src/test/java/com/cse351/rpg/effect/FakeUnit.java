package com.cse351.rpg.effect;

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
import com.cse351.rpg.state.KnockedOutState;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** A tiny Unit for effect tests: 20 attack power (its Strength), 100 max HP and 0 Defense. */
class FakeUnit extends Unit {

    private static final int STRENGTH = 20;
    private static final int VITALITY = 10;
    private static final int XP_REWARD = 10;

    private FakeUnit(String name, Map<DamageType, Affinity> affinities) {
        super(name, new UnitType("fake." + name.toLowerCase(Locale.ROOT), name,
                Map.of(StatType.STRENGTH, STRENGTH, StatType.VITALITY, VITALITY),
                Map.of(), affinities, List.of(), XP_REWARD), 1);
    }

    private FakeUnit(FakeUnit other) {
        super(other);
    }

    /** Makes a unit that takes normal damage of every type. */
    static FakeUnit named(String name) {
        return new FakeUnit(name, Map.of());
    }

    /** Makes a unit that is weak (x1.5) to one damage type. */
    static FakeUnit weakTo(String name, DamageType type) {
        return new FakeUnit(name, Map.of(type, Affinity.WEAK));
    }

    /** Drops the unit to 0 HP and puts it in KnockedOutState, as Battle does. */
    void knockOut() {
        takeDamage(getMaxHp());
        setState(new KnockedOutState());
    }

    @Override
    public List<Skill> getSkills() {
        return List.of();
    }

    @Override
    public int getAttackPower(DamageType type) {
        return getStats().get(StatType.STRENGTH);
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
