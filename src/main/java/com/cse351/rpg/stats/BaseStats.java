package com.cse351.rpg.stats;

import java.util.HashMap;
import java.util.Map;

import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;

/**
 * Base (undecorated) stat values for a unit.
 *
 * This is the concrete component in the Decorator pattern: it holds the raw
 * stat numbers, and decorators such as EquipmentDecorator and BuffDecorator
 * wrap it to add bonuses on top.
 */
public class BaseStats implements StatSource{
    // Raw value of each stat (STRENGTH, DEXTERITY, ...)
    private HashMap<StatType,Integer> values;

    /**
     * Creates base stats from the given values.
     * The map is copied, so later changes to the caller's map
     * do not affect this object.
     *
     * @param values initial value for each stat
     */
    public BaseStats(Map<StatType,Integer> values){
        this.values = new HashMap<>();
        this.values.putAll(values);
    }

    /**
     * Returns the value of the requested stat.
     *
     * @param stat the stat to look up
     * @return the stat's value, or 0 if it was not set
     */
    @Override
    public int get(StatType stat){
        return values.getOrDefault(stat, 0);
    }
}
