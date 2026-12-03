package com.cse351.rpg.core;

/**
 * Decides what an enemy does on its turn and builds the matching command.
 * Pattern: Strategy, role: Strategy.
 */
public interface EnemyAI {

    BattleAction chooseAction(Unit self, BattleContext ctx);
}
