package com.cse351.rpg.combat;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.Unit;

/**
 * The damage formula: power minus the target's Defense times DEFENSE_FACTOR, times the target's
 * affinity multiplier for the damage type, then changed by each active status of the target
 * (Mark raises it, Shield lowers it).
 */
public class DamageCalculator {

    /** Share of the target's Defense that is taken off the power. */
    private static final double DEFENSE_FACTOR = 0.5;
    /** A hit with positive power always deals at least this much before statuses. */
    private static final int MIN_DAMAGE = 1;

    /**
     * Returns the final damage the target takes. The caller takes the HP off. Call it once per real
     * hit, because a Mark on the target pops when it boosts a hit.
     *
     * @param from  the attacker, or the unit that owns a damaging status
     * @param to    the unit that is hit
     * @param type  the damage type, checked against the target's affinity
     * @param power the raw power of the hit, before defense
     */
    public int calculate(Unit from, Unit to, DamageType type, int power) {
        if (power <= 0) {
            return 0;
        }
        double afterDefense = Math.max(MIN_DAMAGE, power - to.getStats().get(StatType.DEFENSE) * DEFENSE_FACTOR);
        int damage = (int) Math.round(afterDefense * to.getAffinity(type).getMultiplier());
        for (StatusEffect status : to.getStatuses()) {
            if (!status.isExpired()) {
                damage = status.modifyIncomingDamage(damage, type);
            }
        }
        return Math.max(0, damage);
    }
}
