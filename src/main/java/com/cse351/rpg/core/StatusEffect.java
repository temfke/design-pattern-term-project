package com.cse351.rpg.core;

/**
 * A timed status on a unit, such as Shield, Mark or Burn. Several kinds can be active at
 * once, and applying a kind the unit already has stacks onto the active one.
 */
public interface StatusEffect {

    StatusKind getKind();

    /** Returns the incoming damage after this status has changed it. */
    int modifyIncomingDamage(int damage, DamageType type);

    /** Called at the start of the owner's turn, for example to deal Burn damage and count down. */
    void onTurnStart(Unit owner, BattleContext ctx);

    /** Merges a newly applied status of the same kind into this one, for example adding a Burn stack. */
    void stackWith(StatusEffect other);

    /** Returns true once the status has run out and should be removed. */
    boolean isExpired();
}
