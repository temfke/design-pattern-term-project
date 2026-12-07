package com.cse351.rpg.enemy;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EnemyAI;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitType;
import com.cse351.rpg.stats.BaseStats;
import com.cse351.rpg.stats.BuffDecorator;

import java.util.List;
import java.util.Objects;

/**
 * A computer-controlled unit. It has its own HP, AP, state, statuses and buffs, shares its
 * UnitType and Skill objects with every enemy of its kind, and asks its EnemyAI what to do.
 * Pattern: Prototype, role: ConcretePrototype. Pattern: Strategy, role: Context (enemy AI).
 * Pattern: Flyweight, role: client of the shared UnitType and Skill objects.
 */
public class Enemy extends Unit {

    private final EnemyAI ai;
    private final List<Skill> skills;

    public Enemy(String name, UnitType type, int level, EnemyAI ai, List<Skill> skills) {
        super(name, type, level);
        this.ai = Objects.requireNonNull(ai, "ai");
        this.skills = List.copyOf(skills);
    }

    // Copy constructor: Unit gives fresh HP, AP, state, statuses and buffs.
    private Enemy(Enemy other) {
        super(other);
        this.ai = other.ai;
        this.skills = other.skills;
    }

    @Override
    public List<Skill> getSkills() {
        return skills;
    }

    /** Physical attacks scale with Strength, elemental ones with Intelligence. */
    @Override
    public int getAttackPower(DamageType type) {
        StatType stat = type == DamageType.PHYSICAL ? StatType.STRENGTH : StatType.INTELLIGENCE;
        return getStats().get(stat);
    }

    /** Enemies ignore the player input and let their AI strategy choose. */
    @Override
    public BattleAction decideAction(BattleContext ctx, PlayerInput input) {
        return ai.chooseAction(this, ctx);
    }

    @Override
    protected StatSource buildStats() {
        StatSource stats = new BaseStats(getType().statsAt(getLevel()));
        for (BuffType buff : getBuffs().keySet()) {
            stats = new BuffDecorator(buff, stats);
        }
        return stats;
    }

    /** Returns the XP given for defeating this enemy. */
    public int getXpReward() {
        return getType().xpRewardAt(getLevel());
    }

    @Override
    public Enemy copy() {
        return new Enemy(this);
    }
}
