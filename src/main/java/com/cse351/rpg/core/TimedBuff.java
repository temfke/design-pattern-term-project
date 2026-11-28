package com.cse351.rpg.core;

/**
 * A temporary stat bonus that lasts a number of turns, added by a support hero.
 *
 * @param stat   the stat to raise
 * @param amount how much to add
 * @param turns  how many turns it lasts
 */
public record TimedBuff(StatType stat, int amount, int turns) {
}
