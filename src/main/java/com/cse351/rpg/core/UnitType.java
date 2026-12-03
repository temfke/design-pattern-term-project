package com.cse351.rpg.core;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The data shared by every unit of one kind, for example all goblins: base stats, growth per
 * level, an affinity per damage type, skill ids and the XP reward. Units of the same kind
 * hold the same UnitType object; their own level, HP and AP stay in {@link Unit}.
 * Pattern: Flyweight, role: Flyweight.
 */
public class UnitType {

    private static final int FIRST_LEVEL = 1;

    private final String id;
    private final String name;
    private final Map<StatType, Integer> baseStats;
    private final Map<StatType, Integer> growth;
    private final Map<DamageType, Affinity> affinities;
    private final List<String> skillIds;
    private final int baseXpReward;

    /**
     * @param id           unique id, for example enemy.goblin or hero.knight
     * @param name         name shown to the player
     * @param baseStats    stats at level 1
     * @param growth       stats added for every level above 1; a missing stat grows by 0
     * @param affinities   affinity per damage type; a missing type counts as NORMAL
     * @param skillIds     ids of the skills this kind of unit has
     * @param baseXpReward XP given for defeating this unit at level 1
     */
    public UnitType(String id, String name, Map<StatType, Integer> baseStats, Map<StatType, Integer> growth,
                    Map<DamageType, Affinity> affinities, List<String> skillIds, int baseXpReward) {
        this.id = id;
        this.name = name;
        this.baseStats = Map.copyOf(baseStats);
        this.growth = Map.copyOf(growth);
        this.affinities = Map.copyOf(affinities);
        this.skillIds = List.copyOf(skillIds);
        this.baseXpReward = baseXpReward;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** Returns the stats at the given level: base stats plus growth for every level above 1. */
    public Map<StatType, Integer> statsAt(int level) {
        int levelsGained = Math.max(0, level - FIRST_LEVEL);
        Map<StatType, Integer> stats = new EnumMap<>(StatType.class);
        for (StatType stat : StatType.values()) {
            int base = baseStats.getOrDefault(stat, 0);
            int perLevel = growth.getOrDefault(stat, 0);
            stats.put(stat, base + perLevel * levelsGained);
        }
        return stats;
    }

    /** Returns how much damage of the given type this kind of unit takes. */
    public Affinity getAffinity(DamageType type) {
        return affinities.getOrDefault(type, Affinity.NORMAL);
    }

    public List<String> getSkillIds() {
        return skillIds;
    }

    /** Returns the XP for defeating a unit of this kind at the given level: the base reward times the level. */
    public int xpRewardAt(int level) {
        return baseXpReward * Math.max(FIRST_LEVEL, level);
    }
}
