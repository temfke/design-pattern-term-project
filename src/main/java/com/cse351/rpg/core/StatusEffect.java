package com.cse351.rpg.core;

/**
 * A timed effect that ticks every turn, such as Burned or Poisoned. Several can stack.
 */
public interface StatusEffect {

    String getName();

    /** Called at the start of the owner's turn to apply the effect. */
    void onTurnStart(Unit owner);

    /** Returns true once the effect has run out and should be removed. */
    boolean isExpired();
}
