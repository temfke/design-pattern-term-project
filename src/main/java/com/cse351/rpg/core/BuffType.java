package com.cse351.rpg.core;

import java.util.Set;

/** Buffs and debuffs that multiply some stats for a number of turns. */
public enum BuffType {
    POWERFUL(1.3, StatType.STRENGTH, StatType.INTELLIGENCE),
    POWERLESS(0.7, StatType.STRENGTH, StatType.INTELLIGENCE),
    DEFENCELESS(0.5, StatType.DEFENSE);

    private final Set<StatType> stats;
    private final double multiplier;

    BuffType(double multiplier, StatType... stats) {
        this.multiplier = multiplier;
        this.stats = Set.of(stats);
    }

    /** Returns true if this buff changes the given stat. */
    public boolean affects(StatType stat) {
        return stats.contains(stat);
    }

    /** Returns the factor an affected stat is multiplied by. */
    public double getMultiplier() {
        return multiplier;
    }
}
