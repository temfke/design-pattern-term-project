package com.cse351.rpg.item;

/**
 * Scaling grade of a weapon, from S (best) to D (worst).
 *
 * Each grade has a multiplier that decides how strongly a weapon's damage
 * scales with the wielder's stats (see Weapon.computeDamage).
 */
public enum ScalingGrade {
    S(1.5),
    A(1.2),
    B(0.6),
    C(0.3),
    D(0.1);

    // Scaling factor applied for this grade (higher grade = stronger scaling)
    private final double multiplier;

    /**
     * Creates a grade with its scaling multiplier.
     *
     * @param multiplier the scaling factor for this grade
     */
    ScalingGrade(double multiplier) {
        this.multiplier = multiplier;
    }

    /**
     * Returns the scaling multiplier of this grade.
     *
     * @return the multiplier (S = 1.5 down to D = 0.1)
     */
    public double getMultiplier() {
        return multiplier;
    }
}
