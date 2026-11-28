package com.cse351.rpg.core;

import java.util.List;

/** What actions, enemy AI and player input can see about the current battle. */
public interface BattleContext {

    List<Unit> getHeroes();

    List<Unit> getEnemies();

    EventBus getEventBus();
}
