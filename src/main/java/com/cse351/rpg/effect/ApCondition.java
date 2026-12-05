package com.cse351.rpg.effect;

import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.state.FrozenState;

/**
 * When a GainApEffect gives its AP back: always, or only when the target is marked, burning,
 * frozen or knocked out.
 */
public enum ApCondition {
    ALWAYS,
    TARGET_MARKED,
    TARGET_BURNING,
    TARGET_FROZEN,
    TARGET_KNOCKED_OUT;

    /** Returns true if the target meets this condition right now. */
    public boolean isMet(Unit target) {
        return switch (this) {
            case ALWAYS -> true;
            case TARGET_MARKED -> target.hasStatus(StatusKind.MARK);
            case TARGET_BURNING -> target.hasStatus(StatusKind.BURN);
            case TARGET_FROZEN -> target.getState() instanceof FrozenState;
            case TARGET_KNOCKED_OUT -> target.isKnockedOut();
        };
    }
}
