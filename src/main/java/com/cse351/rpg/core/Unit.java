package com.cse351.rpg.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A hero or an enemy that takes part in battles. Holds HP, mana, the current
 * condition and the active status effects. Hero and Enemy extend it.
 * Pattern: Prototype, role: Prototype (copy). Pattern: State, role: Context (condition).
 */
public abstract class Unit {

    private final String name;
    private final int maxHp;
    private int currentHp;
    private int mana;
    private StatSource stats;
    private Condition condition;
    private final List<StatusEffect> effects = new ArrayList<>();

    protected Unit(String name, int maxHp, int mana, StatSource stats) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.mana = mana;
        this.stats = stats;
    }

    /** Copy constructor for copy(): full HP, same mana and stats, no condition, a new empty effect list. */
    protected Unit(Unit other) {
        this(other.name, other.maxHp, other.mana, other.stats);
    }

    public String getName() {
        return name;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getMana() {
        return mana;
    }

    public boolean isAlive() {
        return currentHp > 0;
    }

    /** Lowers HP by the given amount, never below 0. The amount is already final. */
    public void takeDamage(int amount, DamageType type) {
        currentHp = Math.max(0, currentHp - Math.max(0, amount));
    }

    /** Raises HP by the given amount, never above max HP. */
    public void heal(int amount) {
        currentHp = Math.min(maxHp, currentHp + Math.max(0, amount));
    }

    /** Spends mana if there is enough. Returns false and spends nothing otherwise. */
    public boolean spendMana(int amount) {
        if (amount > mana) {
            return false;
        }
        mana -= amount;
        return true;
    }

    public StatSource getStats() {
        return stats;
    }

    /** Replaces the stat source, for example with a new decorator chain. */
    protected void setStats(StatSource stats) {
        this.stats = stats;
    }

    /** Returns the current condition, or null before a battle has set one. */
    public Condition getCondition() {
        return condition;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public void addEffect(StatusEffect effect) {
        effects.add(effect);
    }

    /** Returns the active effects. The list can be changed, so the battle can remove expired ones. */
    public List<StatusEffect> getEffects() {
        return effects;
    }

    /** Adds a temporary stat bonus that lasts for the buff's number of turns. */
    public abstract void applyTimedBuff(TimedBuff buff);

    public abstract List<Action> getAvailableActions();

    public abstract int getAttackPower();

    public abstract DamageType getAttackDamageType();

    /** Returns a fresh copy of this unit with its own HP and effect list. */
    public abstract Unit copy();
}
