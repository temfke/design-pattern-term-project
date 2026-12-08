package com.cse351.rpg.core;

import java.io.Serializable;
import java.util.List;

/**
 * The saved state of one hero, stored inside a game save.
 *
 * @param templateId       prototype id the hero was created from, for example hero.knight
 * @param level            the hero's level
 * @param xp               XP gathered towards the next level
 * @param skillPoints      skill points not spent yet
 * @param weaponId         id of the equipped weapon, for example weapon.iron_sword, may be null
 * @param equipmentIds     ids of the equipped rings and talismans
 * @param unlockedSkillIds ids of the skills the hero has unlocked
 * @param loadoutSkillIds  ids of the skills in the 3 Skills menu slots, one entry per slot
 *                         (null for an empty slot)
 */
public record HeroSnapshot(
        String templateId,
        int level,
        int xp,
        int skillPoints,
        String weaponId,
        List<String> equipmentIds,
        List<String> unlockedSkillIds,
        List<String> loadoutSkillIds) implements Serializable {
}
