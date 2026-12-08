package com.cse351.rpg.stats;

import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.item.Equipment;

/**
 * Stat decorator that adds an equipment bonus.
 *
 * It wraps another StatSource and adds the bonus of one piece of Equipment
 * to whatever the wrapped source returns, so equipment can be stacked on
 * top of BaseStats or other decorators.
 * Pattern: Decorator, role: ConcreteDecorator.
 */
public class EquipmentDecorator extends StatDecorator {
    // The piece of equipment whose bonuses are added to the wrapped stats
    private final Equipment equipment;

    /**
     * Wraps the given stat source with an equipment bonus.
     *
     * @param equipment the equipment providing the bonus
     * @param inner     the stat source to decorate
     */
    public EquipmentDecorator(Equipment equipment, StatSource inner) {
        super(inner);
        this.equipment = equipment;
    }

    /**
     * Returns the stat value including the equipment bonus.
     *
     * @param stat the stat to look up
     * @return the inner stat value plus this equipment's bonus for the stat
     */
    @Override
    public int get(StatType stat) {
        return inner.get(stat) + equipment.getBonus(stat);
    }
}
