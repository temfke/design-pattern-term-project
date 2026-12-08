package com.cse351.rpg.stats;

import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;

/**
 * Stat decorator that applies a temporary buff or debuff.
 *
 * It wraps another StatSource and multiplies the stats affected by the
 * BuffType (e.g. POWERFUL raises STRENGTH and INTELLIGENCE by 30%).
 * Stats the buff does not affect pass through unchanged.
 * Pattern: Decorator, role: ConcreteDecorator.
 */
public class BuffDecorator extends StatDecorator {
    // The buff whose multiplier is applied to the wrapped stats
    private final BuffType buff;

    /**
     * Wraps the given stat source with a buff.
     *
     * @param buff  the buff to apply
     * @param inner the stat source to decorate
     */
    public BuffDecorator(BuffType buff, StatSource inner) {
        super(inner);
        this.buff = buff;
    }

    /**
     * Returns the stat value with the buff applied.
     *
     * @param stat the stat to look up
     * @return the inner value multiplied by the buff if it affects this stat,
     *         otherwise the inner value unchanged
     */
    @Override
    public int get(StatType stat) {
        int value = inner.get(stat);
        if (buff.affects(stat)) {
            return (int) Math.round(value * buff.getMultiplier());
        }
        return value;
    }
}
