package com.cse351.rpg.item;

import java.util.HashMap;
import java.util.Map;

import com.cse351.rpg.core.StatType;

/**
 * A piece of equipment that gives stat bonuses to the hero wearing it.
 *
 * It is wrapped by EquipmentDecorator, which adds these bonuses on top of
 * a unit's other stats (Decorator pattern).
 */
public class Equipment {
    // Unique identifier, used to look the item up and to save it
    private final String id;
    // Display name shown to the player
    private final String name;
    // Bonus this equipment gives for each stat (stats not listed give 0)
    private final Map<StatType, Integer> bonus;

    /**
     * Creates a piece of equipment.
     * The bonus map is copied, so later changes to the caller's map
     * do not affect this object.
     *
     * @param id    unique identifier
     * @param name  display name
     * @param bonus bonus value for each stat
     */
    public Equipment(String id, String name, Map<StatType, Integer> bonus) {
        this.id = id;
        this.name = name;
        this.bonus = new HashMap<>(bonus);
    }

    /**
     * Returns the bonus this equipment gives for a stat.
     *
     * @param stat the stat to look up
     * @return the bonus, or 0 if the equipment does not affect that stat
     */
    public int getBonus(StatType stat) {
        return bonus.getOrDefault(stat, 0);
    }

    /** Returns the unique identifier of this equipment. */
    public String getId() {
        return id;
    }

    /** Returns the display name of this equipment. */
    public String getName() {
        return name;
    }
}
