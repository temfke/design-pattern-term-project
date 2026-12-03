package com.cse351.rpg.core;

/** The kinds of {@link StatusEffect}. A unit has at most one active status of each kind; re-applying stacks it. */
public enum StatusKind {
    /** Lowers the damage the unit takes. */
    SHIELD,
    /** Raises the damage the unit takes. */
    MARK,
    /** Deals fire damage at the start of each of the unit's turns. */
    BURN
}
