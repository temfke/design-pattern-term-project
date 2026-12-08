package com.cse351.rpg.level;

import java.util.ArrayList;
import java.util.List;

/** The 16 levels of the campaign, in order, with a boss on every fourth one. */
public class LevelCatalog {

    public static final int LEVEL_COUNT = 16;

    private static final int BOSS_INTERVAL = 4;
    /** Enemy level goes up by one every this many levels. */
    private static final int LEVELS_PER_ENEMY_LEVEL = 2;

    private static final String GOBLIN = "enemy.goblin";
    private static final String WOLF = "enemy.wolf";
    private static final String SKELETON = "enemy.skeleton";
    private static final String IMP = "enemy.fire_imp";
    private static final String WRAITH = "enemy.frost_wraith";
    private static final String STORM = "enemy.storm_elemental";
    private static final String ORC = "enemy.orc_brute";
    private static final String DARK_KNIGHT = "enemy.dark_knight";

    private static final String POTION = "item.potion";
    private static final String FEATHER = "item.phoenix_feather";

    private final List<LevelDefinition> levels = new ArrayList<>();

    public LevelCatalog() {
        addFirstAct();
        addSecondAct();
        addThirdAct();
        addFinalAct();
    }

    /** Returns level n, where the first level is 1. */
    public LevelDefinition get(int n) {
        if (n < 1 || n > levels.size()) {
            throw new IllegalArgumentException("There is no level " + n);
        }
        return levels.get(n - 1);
    }

    public int count() {
        return levels.size();
    }

    private void addFirstAct() {
        add(List.of(GOBLIN, GOBLIN), List.of(POTION));
        add(List.of(GOBLIN, WOLF), List.of("hero.ranger", POTION));
        add(List.of(SKELETON, WOLF, GOBLIN), List.of("equip.iron_ring", "equip.swift_ring", FEATHER));
        add(List.of("boss.level4", GOBLIN, GOBLIN), List.of("weapon.war_hammer", POTION));
    }

    private void addSecondAct() {
        add(List.of(SKELETON, IMP, GOBLIN), List.of(POTION, "equip.ember_ring"));
        add(List.of(IMP, IMP, WOLF), List.of(POTION, FEATHER, "equip.sage_talisman"));
        add(List.of(WRAITH, SKELETON, WOLF), List.of(POTION, "weapon.steel_sword"));
        add(List.of("boss.level8", WRAITH, SKELETON), List.of("hero.paladin", FEATHER));
    }

    private void addThirdAct() {
        add(List.of(ORC, IMP, WRAITH), List.of(POTION, "equip.life_talisman"));
        add(List.of(STORM, STORM, SKELETON), List.of(POTION, FEATHER));
        add(List.of(ORC, STORM, WRAITH), List.of(POTION, "equip.guard_talisman"));
        add(List.of("boss.level12", STORM, ORC), List.of("weapon.rune_staff"));
    }

    private void addFinalAct() {
        add(List.of(DARK_KNIGHT, ORC, IMP), List.of(POTION, FEATHER));
        add(List.of(DARK_KNIGHT, STORM, WRAITH), List.of("weapon.dragon_blade"));
        add(List.of(DARK_KNIGHT, DARK_KNIGHT, SKELETON), List.of(FEATHER, POTION));
        add(List.of("boss.level16", DARK_KNIGHT, STORM), List.of(POTION));
    }

    // The number, the boss flag and the enemy level all follow from the position in the list.
    private void add(List<String> enemyIds, List<String> rewardPool) {
        int number = levels.size() + 1;
        boolean boss = number % BOSS_INTERVAL == 0;
        int enemyLevel = (number + 1) / LEVELS_PER_ENEMY_LEVEL;
        levels.add(new LevelDefinition(number, boss, enemyIds, enemyLevel, rewardPool));
    }
}
