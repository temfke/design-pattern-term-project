package com.cse351.rpg.level;

import java.util.List;

/**
 * The description of one level.
 *
 * @param number     level number, starting at 1
 * @param boss       true for a boss level
 * @param enemyIds   template ids of the enemies; an id may appear more than once
 * @param enemyLevel level every enemy of this level has
 * @param rewardPool item ids that can drop, and hero ids that join after this level
 */
public record LevelDefinition(
        int number,
        boolean boss,
        List<String> enemyIds,
        int enemyLevel,
        List<String> rewardPool) {

    public LevelDefinition {
        enemyIds = List.copyOf(enemyIds);
        rewardPool = List.copyOf(rewardPool);
    }
}
