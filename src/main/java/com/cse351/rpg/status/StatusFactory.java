package com.cse351.rpg.status;

import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.StatusKind;

/**
 * Creates the right StatusEffect for a StatusKind, so ApplyStatusEffect and skill data only
 * name the kind, a value and a duration.
 */
public class StatusFactory {

    /**
     * Creates a new status.
     *
     * @param kind  which status to create
     * @param value the reduction for SHIELD, the extra damage for MARK, the stacks for BURN
     * @param turns how many of the owner's turns it lasts; ignored for MARK, which lasts until a hit pops it
     */
    public StatusEffect create(StatusKind kind, double value, int turns) {
        return switch (kind) {
            case SHIELD -> new ShieldStatus(value, turns);
            case MARK -> new MarkStatus(value);
            case BURN -> new BurnStatus((int) Math.round(value), turns);
        };
    }
}
