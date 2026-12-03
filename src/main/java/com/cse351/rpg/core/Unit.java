package com.cse351.rpg.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A hero or an enemy that takes part in battles. It holds the per-unit data (level, HP, AP,
 * state, statuses and buffs); the data shared by its kind lives in its {@link UnitType}.
 * Hero (Member 2) and Enemy (Member 3) extend it.
 * Pattern: Prototype, role: Prototype (copy). Pattern: State, role: Context (state).
 * Pattern: Flyweight, role: client of the shared UnitType.
 * Pattern: Decorator, role: client that keeps the outermost StatSource in stats.
 */
public abstract class Unit {

    public static final int START_AP = 3;
    public static final int MAX_AP = 9;
    /** Max HP is the Vitality stat times this number. */
    public static final int HP_PER_VITALITY = 10;

    private static final int MIN_LEVEL = 1;
    private static final int MIN_HP = 1;

    private final String name;
    private final UnitType type;
    private int level;
    private int currentHp;
    private int ap;
    private UnitState state;
    private final List<StatusEffect> statuses = new ArrayList<>();
    private final Map<BuffType, Integer> buffs = new EnumMap<>(BuffType.class);

    /**
     * The outermost stat wrapper. It is built on first use (not in the constructor, because
     * a subclass's own fields are not set yet there), so read it through getStats().
     */
    protected StatSource stats;

    /** Creates a unit with START_AP and full HP. */
    protected Unit(String name, UnitType type, int level) {
        this.name = Objects.requireNonNull(name, "name");
        this.type = Objects.requireNonNull(type, "type");
        this.level = Math.max(MIN_LEVEL, level);
        this.ap = START_AP;
    }

    /**
     * Copy constructor for copy(): same name, kind and level, but fresh HP (full), AP, state,
     * statuses and buffs. The UnitType is shared, not copied.
     */
    protected Unit(Unit other) {
        this(other.name, other.type, other.level);
    }

    public String getName() {
        return name;
    }

    public UnitType getType() {
        return type;
    }

    public int getLevel() {
        return level;
    }

    /** Sets the level, for example on a level up or for a new enemy, and rebuilds the stats. */
    public void setLevel(int level) {
        this.level = Math.max(MIN_LEVEL, level);
        refreshStats();
    }

    // ---------- HP ----------

    public int getCurrentHp() {
        ensureStats();
        return currentHp;
    }

    /** Returns max HP: Vitality times HP_PER_VITALITY, at least 1. */
    public int getMaxHp() {
        return Math.max(MIN_HP, getStats().get(StatType.VITALITY) * HP_PER_VITALITY);
    }

    /**
     * Lowers HP by an amount that is already final (the damage formula has run). HP never
     * goes below 0. Returns the HP actually lost.
     */
    public int takeDamage(int amount) {
        ensureStats();
        int lost = Math.min(currentHp, Math.max(0, amount));
        currentHp -= lost;
        return lost;
    }

    /** Raises HP, never above max HP. Does nothing to a knocked-out unit, which needs revive(). */
    public void heal(int amount) {
        if (amount <= 0 || isKnockedOut()) {
            return;
        }
        currentHp = Math.min(getMaxHp(), currentHp + amount);
    }

    /**
     * Brings a knocked-out unit back with the given share of its max HP (0.3 = 30%), at least 1.
     * Does nothing if the unit is not knocked out. The caller sets the state back to Normal.
     */
    public void revive(double hpPercent) {
        if (!isKnockedOut()) {
            return;
        }
        int hp = (int) Math.round(getMaxHp() * hpPercent);
        currentHp = Math.min(getMaxHp(), Math.max(MIN_HP, hp));
    }

    /** Returns true if HP is 0 or the current state is KnockedOut. */
    public boolean isKnockedOut() {
        return getCurrentHp() <= 0 || (state != null && state.isKnockedOut());
    }

    // ---------- AP ----------

    public int getAp() {
        return ap;
    }

    /** Adds AP, never above MAX_AP. Does nothing when n is 0 or less. */
    public void gainAp(int n) {
        if (n > 0) {
            ap = Math.min(MAX_AP, ap + n);
        }
    }

    /** Spends AP if there is enough. Returns false and spends nothing otherwise. */
    public boolean spendAp(int n) {
        if (n < 0 || n > ap) {
            return false;
        }
        ap -= n;
        return true;
    }

    /** Sets AP back to START_AP, at the start of every battle. */
    public void resetAp() {
        ap = START_AP;
    }

    // ---------- State ----------

    /** Returns the current state, or null before a battle has set one. */
    public UnitState getState() {
        return state;
    }

    public void setState(UnitState state) {
        this.state = state;
    }

    // ---------- Statuses ----------

    /** Adds a status. If one of the same kind is already active, the new one stacks onto it instead. */
    public void addStatus(StatusEffect status) {
        for (StatusEffect active : statuses) {
            if (active.getKind() == status.getKind()) {
                active.stackWith(status);
                return;
            }
        }
        statuses.add(status);
    }

    /** Returns true if a status of the given kind is active and not expired. */
    public boolean hasStatus(StatusKind kind) {
        for (StatusEffect status : statuses) {
            if (status.getKind() == kind && !status.isExpired()) {
                return true;
            }
        }
        return false;
    }

    /** Returns the active statuses. The list can be changed, so the battle can remove expired ones. */
    public List<StatusEffect> getStatuses() {
        return statuses;
    }

    // ---------- Buffs ----------

    /** Gives a buff or debuff for a number of turns. Re-applying keeps the longer duration. */
    public void applyBuff(BuffType buff, int turns) {
        if (turns <= 0) {
            return;
        }
        buffs.merge(buff, turns, Math::max);
        refreshStats();
    }

    /** Counts every buff down by one turn, drops the ones that run out and rebuilds the stats if any did. */
    public void tickBuffs() {
        boolean anyExpired = false;
        Iterator<Map.Entry<BuffType, Integer>> it = buffs.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BuffType, Integer> entry = it.next();
            int turnsLeft = entry.getValue() - 1;
            if (turnsLeft <= 0) {
                it.remove();
                anyExpired = true;
            } else {
                entry.setValue(turnsLeft);
            }
        }
        if (anyExpired) {
            refreshStats();
        }
    }

    /** Returns the active buffs with their turns left, read-only. buildStats() wraps one BuffDecorator per entry. */
    public Map<BuffType, Integer> getBuffs() {
        return Collections.unmodifiableMap(buffs);
    }

    // ---------- Stats ----------

    /** Returns the outermost stat wrapper (base stats, then equipment, then buffs). */
    public StatSource getStats() {
        ensureStats();
        return stats;
    }

    /** Returns how much damage of the given type this unit takes, from its UnitType. */
    public Affinity getAffinity(DamageType damageType) {
        return type.getAffinity(damageType);
    }

    /**
     * Rebuilds the stat chain with buildStats(). Call it whenever the level, equipment or buffs
     * change. The first build sets HP to full. Later builds keep the damage taken the same, so a
     * unit at full HP stays full when max HP grows, a living unit never drops below 1 HP, and a
     * knocked-out unit stays at 0.
     */
    protected void refreshStats() {
        boolean firstBuild = stats == null;
        int oldMaxHp = firstBuild ? 0 : getMaxHp();
        stats = Objects.requireNonNull(buildStats(), "buildStats() must not return null");
        int newMaxHp = getMaxHp();
        if (firstBuild) {
            currentHp = newMaxHp;
        } else if (currentHp > 0) {
            int damageTaken = oldMaxHp - currentHp;
            currentHp = Math.min(newMaxHp, Math.max(MIN_HP, newMaxHp - damageTaken));
        }
    }

    private void ensureStats() {
        if (stats == null) {
            refreshStats();
        }
    }

    // ---------- Implemented by Hero and Enemy ----------

    /** Returns the skills this unit can use in battle (a hero's 3 equipped skills, an enemy's skills). */
    public abstract List<Skill> getSkills();

    /** Returns the power of a normal attack of the given damage type, before the damage formula. */
    public abstract int getAttackPower(DamageType type);

    /** Returns the command for this turn: a hero asks the player input, an enemy asks its EnemyAI. */
    public abstract BattleAction decideAction(BattleContext ctx, PlayerInput input);

    /**
     * Builds the stat chain from scratch: base stats from getType().statsAt(getLevel()), then
     * equipment, then one decorator per entry in getBuffs(). Must not call getStats().
     */
    protected abstract StatSource buildStats();

    /** Returns a fresh copy of this unit with its own HP, AP, state, statuses and buffs. */
    public abstract Unit copy();
}
