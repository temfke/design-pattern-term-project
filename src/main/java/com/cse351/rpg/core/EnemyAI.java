package com.cse351.rpg.core;

/**
 * Decides what an enemy does on its turn.
 * Pattern: Strategy, role: Strategy.
 */
public interface EnemyAI {

    ActionChoice chooseAction(Unit self, BattleContext ctx);
}
