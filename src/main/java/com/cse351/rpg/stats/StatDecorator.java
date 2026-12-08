package com.cse351.rpg.stats;

import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;

/**
 * Abstract decorator for stats.
 *
 * It implements StatSource and wraps another StatSource, so decorators can be
 * stacked on top of BaseStats. By default it passes every request straight to
 * the wrapped object; subclasses such as EquipmentDecorator and BuffDecorator
 * override get() to add their own bonus.
 * Pattern: Decorator, role: Decorator.
 */
public abstract class StatDecorator implements StatSource {
    // The wrapped stat source (BaseStats or another decorator)
    protected final StatSource inner;

    /**
     * Wraps the given stat source.
     *
     * @param inner the stat source to decorate
     */
    protected StatDecorator(StatSource inner) {
        this.inner = inner;
    }

    /**
     * Returns the stat value from the wrapped object unchanged.
     * Subclasses override this to modify the value.
     *
     * @param stat the stat to look up
     * @return the value of the stat from the inner stat source
     */
    @Override
    public int get(StatType stat) {
        return inner.get(stat);
    }
}
