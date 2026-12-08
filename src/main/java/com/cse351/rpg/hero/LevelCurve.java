package com.cse351.rpg.hero;

/**
 * Defines how much XP a hero needs to level up.
 *
 * The cost grows with the square of the current level, so early levels
 * come quickly and later ones take longer. All numbers are constants
 * so they can be changed while balancing.
 */
public final class LevelCurve {
    /** Highest level a hero can reach. */
    public static final int MAX_LEVEL = 30;

    // XP needed to go from level 1 to level 2 (cost scales from this)
    private static final int BASE_XP = 100;

    // Utility class, so it should not be instantiated
    private LevelCurve() {
    }

    /**
     * Returns the XP needed to go from the given level to the next one.
     * Formula: BASE_XP * level * level.
     *
     * @param level the hero's current level (1 or higher)
     * @return the XP cost of the next level, or Integer.MAX_VALUE
     *         if the hero is already at MAX_LEVEL
     */
    public static int xpToNext(int level) {
        if (level >= MAX_LEVEL) {
            return Integer.MAX_VALUE;
        }
        return BASE_XP * level * level;
    }
}