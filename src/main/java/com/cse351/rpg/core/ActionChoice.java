package com.cse351.rpg.core;

import java.util.List;

/**
 * The action a unit picked for its turn and the units it is aimed at.
 *
 * @param action  the chosen action
 * @param targets the chosen targets
 */
public record ActionChoice(Action action, List<Unit> targets) {
}
