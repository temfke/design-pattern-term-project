package com.cse351.rpg.data;

import com.cse351.rpg.core.Affinity;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.UnitType;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates every unit kind once and hands out the same shared object for an id, so any number of
 * goblins hold one set of base stats, growth, affinities and skill ids.
 * Pattern: Flyweight, role: FlyweightFactory.
 */
public class UnitTypeRegistry {

    // Stat blocks, always in the order: Strength, Dexterity, Intelligence, Vitality, Defense.
    private static final Stats KNIGHT_BASE = new Stats(22, 10, 5, 18, 14);
    private static final Stats KNIGHT_GROWTH = new Stats(3, 1, 0, 3, 2);
    private static final Stats PYROMANCER_BASE = new Stats(18, 12, 22, 13, 8);
    private static final Stats PYROMANCER_GROWTH = new Stats(3, 1, 3, 2, 1);
    private static final Stats CLERIC_BASE = new Stats(17, 11, 18, 15, 10);
    private static final Stats CLERIC_GROWTH = new Stats(3, 1, 2, 2, 1);
    private static final Stats RANGER_BASE = new Stats(21, 18, 8, 14, 9);
    private static final Stats RANGER_GROWTH = new Stats(3, 2, 1, 2, 1);
    private static final Stats PALADIN_BASE = new Stats(23, 9, 12, 20, 15);
    private static final Stats PALADIN_GROWTH = new Stats(3, 1, 1, 3, 2);

    private static final Stats GOBLIN_BASE = new Stats(17, 13, 3, 7, 5);
    private static final Stats WOLF_BASE = new Stats(18, 16, 2, 7, 4);
    private static final Stats SKELETON_BASE = new Stats(18, 8, 4, 9, 7);
    private static final Stats FIRE_IMP_BASE = new Stats(8, 12, 17, 7, 4);
    private static final Stats FROST_WRAITH_BASE = new Stats(8, 11, 18, 9, 6);
    private static final Stats STORM_ELEMENTAL_BASE = new Stats(8, 14, 19, 10, 6);
    private static final Stats ORC_BRUTE_BASE = new Stats(24, 7, 3, 15, 8);
    private static final Stats DARK_KNIGHT_BASE = new Stats(23, 10, 10, 15, 12);
    private static final Stats LIGHT_GROWTH = new Stats(3, 1, 3, 2, 1);
    private static final Stats HEAVY_GROWTH = new Stats(4, 1, 3, 2, 1);

    private static final Stats WARLORD_BASE = new Stats(34, 11, 8, 44, 9);
    private static final Stats TYRANT_BASE = new Stats(28, 12, 32, 46, 10);
    private static final Stats COLOSSUS_BASE = new Stats(26, 12, 28, 44, 10);
    private static final Stats ABYSS_LORD_BASE = new Stats(32, 13, 34, 56, 12);
    private static final Stats BOSS_GROWTH = new Stats(3, 1, 3, 5, 1);

    private static final int HERO_XP = 0;
    private static final int GOBLIN_XP = 35;
    private static final int WOLF_XP = 40;
    private static final int SKELETON_XP = 40;
    private static final int FIRE_IMP_XP = 45;
    private static final int FROST_WRAITH_XP = 55;
    private static final int STORM_ELEMENTAL_XP = 60;
    private static final int ORC_BRUTE_XP = 65;
    private static final int DARK_KNIGHT_XP = 75;
    private static final int WARLORD_XP = 150;
    private static final int TYRANT_XP = 200;
    private static final int COLOSSUS_XP = 250;
    private static final int ABYSS_LORD_XP = 300;

    private final Map<String, UnitType> types = new LinkedHashMap<>();

    /** Creates a registry that already holds every hero, enemy and boss of the game. */
    public UnitTypeRegistry() {
        registerStarterHeroes();
        registerDropHeroes();
        registerEarlyEnemies();
        registerLateEnemies();
        registerBosses();
    }

    /** Returns the one shared UnitType with this id. */
    public UnitType get(String id) {
        UnitType type = types.get(id);
        if (type == null) {
            throw new IllegalArgumentException("Unknown unit type: " + id);
        }
        return type;
    }

    /** Adds a unit kind. An id can be registered only once, so a shared object is never replaced. */
    public void register(UnitType type) {
        if (types.putIfAbsent(type.getId(), type) != null) {
            throw new IllegalArgumentException("Unit type already registered: " + type.getId());
        }
    }

    /** Returns every registered id, in registration order. */
    public List<String> getIds() {
        return List.copyOf(types.keySet());
    }

    private void registerStarterHeroes() {
        add("hero.knight", "Knight", KNIGHT_BASE, KNIGHT_GROWTH, HERO_XP,
                affinities(List.of(), List.of(DamageType.PHYSICAL)),
                "skill.slash", "skill.guard", "skill.sunder", "skill.war_cry");
        add("hero.pyromancer", "Pyromancer", PYROMANCER_BASE, PYROMANCER_GROWTH, HERO_XP,
                affinities(List.of(DamageType.ICE), List.of(DamageType.FIRE)),
                "skill.fireball", "skill.kindle", "skill.combust", "skill.flame_wave");
        add("hero.cleric", "Cleric", CLERIC_BASE, CLERIC_GROWTH, HERO_XP,
                affinities(List.of(), List.of(DamageType.ELECTRIC)),
                "skill.heal", "skill.smite", "skill.revive", "skill.group_heal");
    }

    private void registerDropHeroes() {
        add("hero.ranger", "Ranger", RANGER_BASE, RANGER_GROWTH, HERO_XP,
                affinities(List.of(DamageType.ELECTRIC), List.of(DamageType.ICE)),
                "skill.mark_shot", "skill.piercing_arrow", "skill.frost_bolt", "skill.volley");
        add("hero.paladin", "Paladin", PALADIN_BASE, PALADIN_GROWTH, HERO_XP,
                affinities(List.of(DamageType.FIRE), List.of(DamageType.PHYSICAL)),
                "skill.holy_strike", "skill.aegis", "skill.execute", "skill.revive");
    }

    private void registerEarlyEnemies() {
        add("enemy.goblin", "Goblin", GOBLIN_BASE, LIGHT_GROWTH, GOBLIN_XP,
                affinities(List.of(DamageType.FIRE), List.of()),
                "skill.slash");
        add("enemy.wolf", "Wolf", WOLF_BASE, LIGHT_GROWTH, WOLF_XP,
                affinities(List.of(DamageType.FIRE), List.of(DamageType.ICE)),
                "skill.bite");
        add("enemy.skeleton", "Skeleton", SKELETON_BASE, LIGHT_GROWTH, SKELETON_XP,
                affinities(List.of(DamageType.ELECTRIC), List.of(DamageType.ICE)),
                "skill.slash", "skill.guard");
        add("enemy.fire_imp", "Fire Imp", FIRE_IMP_BASE, LIGHT_GROWTH, FIRE_IMP_XP,
                affinities(List.of(DamageType.ICE), List.of(DamageType.FIRE)),
                "skill.fireball");
    }

    private void registerLateEnemies() {
        add("enemy.frost_wraith", "Frost Wraith", FROST_WRAITH_BASE, LIGHT_GROWTH, FROST_WRAITH_XP,
                affinities(List.of(DamageType.FIRE), List.of(DamageType.ICE, DamageType.PHYSICAL)),
                "skill.frost_bolt");
        add("enemy.storm_elemental", "Storm Elemental", STORM_ELEMENTAL_BASE, LIGHT_GROWTH, STORM_ELEMENTAL_XP,
                affinities(List.of(DamageType.ICE), List.of(DamageType.ELECTRIC)),
                "skill.smite", "skill.thunderclap");
        add("enemy.orc_brute", "Orc Brute", ORC_BRUTE_BASE, HEAVY_GROWTH, ORC_BRUTE_XP,
                affinities(List.of(DamageType.ELECTRIC), List.of()),
                "skill.crush");
        add("enemy.dark_knight", "Dark Knight", DARK_KNIGHT_BASE, HEAVY_GROWTH, DARK_KNIGHT_XP,
                affinities(List.of(DamageType.ELECTRIC), List.of(DamageType.PHYSICAL)),
                "skill.sunder", "skill.crush");
    }

    private void registerBosses() {
        add("boss.level4", "Goblin Warlord", WARLORD_BASE, BOSS_GROWTH, WARLORD_XP,
                affinities(List.of(DamageType.FIRE), List.of()),
                "skill.war_cry", "skill.crush");
        add("boss.level8", "Frost Tyrant", TYRANT_BASE, BOSS_GROWTH, TYRANT_XP,
                affinities(List.of(DamageType.FIRE), List.of(DamageType.ICE)),
                "skill.frost_bolt", "skill.frost_nova");
        add("boss.level12", "Storm Colossus", COLOSSUS_BASE, BOSS_GROWTH, COLOSSUS_XP,
                affinities(List.of(DamageType.ICE), List.of(DamageType.ELECTRIC)),
                "skill.smite", "skill.thunderclap");
        add("boss.level16", "Abyss Lord", ABYSS_LORD_BASE, BOSS_GROWTH, ABYSS_LORD_XP,
                affinities(List.of(DamageType.ELECTRIC), List.of(DamageType.FIRE)),
                "skill.crush", "skill.cataclysm");
    }

    private void add(String id, String name, Stats base, Stats growth, int baseXp,
                     Map<DamageType, Affinity> affinities, String... skillIds) {
        register(new UnitType(id, name, base.toMap(), growth.toMap(), affinities, List.of(skillIds), baseXp));
    }

    /** Builds a full affinity table: every damage type not listed is NORMAL. */
    private static Map<DamageType, Affinity> affinities(List<DamageType> weak, List<DamageType> resistant) {
        Map<DamageType, Affinity> table = new EnumMap<>(DamageType.class);
        for (DamageType type : DamageType.values()) {
            table.put(type, Affinity.NORMAL);
        }
        weak.forEach(type -> table.put(type, Affinity.WEAK));
        resistant.forEach(type -> table.put(type, Affinity.RESISTANT));
        return table;
    }

    /** One value per stat, so a stat block can be written on one line. */
    private record Stats(int strength, int dexterity, int intelligence, int vitality, int defense) {

        private Map<StatType, Integer> toMap() {
            Map<StatType, Integer> map = new EnumMap<>(StatType.class);
            for (StatType stat : StatType.values()) {
                map.put(stat, valueOf(stat));
            }
            return map;
        }

        private int valueOf(StatType stat) {
            return switch (stat) {
                case STRENGTH -> strength;
                case DEXTERITY -> dexterity;
                case INTELLIGENCE -> intelligence;
                case VITALITY -> vitality;
                case DEFENSE -> defense;
            };
        }
    }
}
