package com.cse351.rpg.core;

import java.util.List;
import java.util.Map;

/**
 * The saved state of one hero, stored inside a game save.
 *
 * @param templateId       prototype id the hero was created from, for example hero.knight
 * @param name             the hero's name
 * @param baseStats        permanent stats before any equipment or buffs
 * @param weaponId         id of the equipped weapon, for example weapon.iron_sword
 * @param equippedItemIds  ids of the equipped rings and talismans
 * @param unlockedSkillIds ids of the skills the hero has unlocked
 */
public record HeroSnapshot(
        String templateId,
        String name,
        Map<StatType, Integer> baseStats,
        String weaponId,
        List<String> equippedItemIds,
        List<String> unlockedSkillIds) {
}
