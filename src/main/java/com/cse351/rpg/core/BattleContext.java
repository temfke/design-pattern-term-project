package com.cse351.rpg.core;

import java.util.List;

/** What effects, actions, enemy AI and player input can see and do in the current battle. */
public interface BattleContext {

    List<Unit> getHeroes();

    List<Unit> getEnemies();

    /** Returns the units on the same side as the given unit, including itself. */
    List<Unit> alliesOf(Unit unit);

    /** Returns the units on the other side from the given unit. */
    List<Unit> opponentsOf(Unit unit);

    /** Returns the party's shared item inventory. */
    Inventory getInventory();

    EventBus getEventBus();

    /**
     * Runs the damage formula (defense, affinity, statuses), takes the HP off the target
     * and publishes the result. Returns the damage actually dealt.
     */
    int dealDamage(Unit from, Unit to, DamageType type, int power);
}
