package com.cse351.rpg.core;

/** How much damage of one {@link DamageType} a unit type takes: more when weak, less when resistant. */
public enum Affinity {
    WEAK(1.5),
    NORMAL(1.0),
    RESISTANT(0.5);

    private final double multiplier;

    Affinity(double multiplier) {
        this.multiplier = multiplier;
    }

    /** Returns the factor the incoming damage is multiplied by. */
    public double getMultiplier() {
        return multiplier;
    }
}
