package com.cse351.rpg.item;

import java.util.HashMap;
import java.util.Map;

import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;

/**
 * A weapon that deals damage based on a fixed base value plus scaling
 * from the wielder's stats.
 *
 * Every stat in the grades map adds that stat times its grade's
 * multiplier, so a staff with an INTELLIGENCE grade scales with
 * Intelligence and a sword with a STRENGTH grade scales with Strength.
 */
public class Weapon {
    // Unique identifier, used to look the weapon up and to save it
    private final String id;
    // Display name shown to the player
    private final String name;
    // Damage the weapon deals before any stat scaling
    private final int baseDamage;
    // Scaling grade for each stat (stats not listed have no grade)
    private final Map<StatType, ScalingGrade> grades;

    /**
     * Creates a weapon.
     * The grades map is copied, so later changes to the caller's map
     * do not affect this object.
     *
     * @param id         unique identifier
     * @param name       display name
     * @param baseDamage damage before scaling
     * @param grades     scaling grade for each stat
     */
    public Weapon(String id, String name, int baseDamage, Map<StatType, ScalingGrade> grades) {
        this.id = id;
        this.name = name;
        this.baseDamage = baseDamage;
        this.grades = new HashMap<>(grades);
    }

    /**
     * Computes the damage this weapon deals for the given stats.
     * Damage = baseDamage + the sum, over every graded stat, of
     * stat value * grade multiplier.
     * A weapon with no grades returns only baseDamage.
     *
     * @param stats the wielder's stats (including equipment and buffs)
     * @return the damage, rounded to the nearest int
     */
    public int computeDamage(StatSource stats) {
        double scaling = 0;
        for (Map.Entry<StatType, ScalingGrade> grade : grades.entrySet()) {
            scaling += stats.get(grade.getKey()) * grade.getValue().getMultiplier();
        }
        return (int) Math.round(baseDamage + scaling);
    }

    /** Returns the unique identifier of this weapon. */
    public String getId() {
        return id;
    }

    /** Returns the display name of this weapon. */
    public String getName() {
        return name;
    }
}
