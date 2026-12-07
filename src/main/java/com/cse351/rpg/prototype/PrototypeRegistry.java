package com.cse351.rpg.prototype;

import com.cse351.rpg.ai.AggressiveAI;
import com.cse351.rpg.ai.BossAI;
import com.cse351.rpg.ai.RandomAI;
import com.cse351.rpg.core.EnemyAI;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitType;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import com.cse351.rpg.enemy.Enemy;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.hero.SkillTree;
import com.cse351.rpg.item.ItemCatalog;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Holds one ready-made template per hero and enemy kind and builds new units by copying them, so
 * nothing else has to know how a unit is assembled.
 * Pattern: Prototype, role: PrototypeRegistry.
 */
public class PrototypeRegistry {

    private static final int TEMPLATE_LEVEL = 1;
    /** A new hero already knows the first skills of its type, up to this many. */
    private static final int STARTING_SKILLS = 2;

    private final Map<String, Unit> templates = new LinkedHashMap<>();
    private final UnitTypeRegistry types;
    private final SkillCatalog skills;
    private final ItemCatalog items;

    /** Creates the registry and registers a template for every hero, enemy and boss. */
    public PrototypeRegistry(UnitTypeRegistry types, SkillCatalog skills, ItemCatalog items) {
        this.types = types;
        this.skills = skills;
        this.items = items;
        registerHeroes();
        registerEnemies();
    }

    /** Adds a template under an id. The template itself is never handed out, only copies of it. */
    public void register(String id, Unit template) {
        if (templates.putIfAbsent(id, template) != null) {
            throw new IllegalArgumentException("Template already registered: " + id);
        }
    }

    /** Returns a new level 1 hero with its own XP, skill tree and Skills menu. */
    public Hero newHero(String id) {
        if (template(id) instanceof Hero hero) {
            return hero.copy();
        }
        throw new IllegalArgumentException("Not a hero template: " + id);
    }

    /** Returns a new enemy at the given level: a copy of the template, then the level set. */
    public Enemy newEnemy(String id, int level) {
        if (template(id) instanceof Enemy template) {
            Enemy enemy = template.copy();
            enemy.setLevel(level);
            return enemy;
        }
        throw new IllegalArgumentException("Not an enemy template: " + id);
    }

    private Unit template(String id) {
        Unit template = templates.get(id);
        if (template == null) {
            throw new IllegalArgumentException("Unknown template: " + id);
        }
        return template;
    }

    private void registerHeroes() {
        registerHero("hero.knight", "weapon.iron_sword");
        registerHero("hero.pyromancer", "weapon.ember_staff");
        registerHero("hero.cleric", "weapon.oak_mace");
        registerHero("hero.ranger", "weapon.hunting_bow");
        registerHero("hero.paladin", "weapon.war_hammer");
    }

    private void registerEnemies() {
        EnemyAI random = new RandomAI();
        EnemyAI aggressive = new AggressiveAI();
        EnemyAI boss = new BossAI();
        registerEnemy("enemy.goblin", random);
        registerEnemy("enemy.wolf", aggressive);
        registerEnemy("enemy.skeleton", random);
        registerEnemy("enemy.fire_imp", random);
        registerEnemy("enemy.frost_wraith", random);
        registerEnemy("enemy.storm_elemental", random);
        registerEnemy("enemy.orc_brute", aggressive);
        registerEnemy("enemy.dark_knight", aggressive);
        registerEnemy("boss.level4", boss);
        registerEnemy("boss.level8", boss);
        registerEnemy("boss.level12", boss);
        registerEnemy("boss.level16", boss);
    }

    private void registerHero(String id, String weaponId) {
        UnitType type = types.get(id);
        Map<String, Skill> tree = new LinkedHashMap<>();
        skills.getAll(type.getSkillIds()).forEach(skill -> tree.put(skill.getId(), skill));
        Set<String> known = new LinkedHashSet<>(type.getSkillIds().stream().limit(STARTING_SKILLS).toList());
        Hero hero = new Hero(type.getName(), type, TEMPLATE_LEVEL, items, new SkillTree(tree, known));
        hero.equipWeapon(items.weapon(weaponId));
        int slot = 0;
        for (String skillId : known) {
            hero.equipSkill(slot++, skillId);
        }
        register(id, hero);
    }

    // The AI strategies keep no per-enemy data, so enemies of different kinds can share them.
    private void registerEnemy(String id, EnemyAI ai) {
        UnitType type = types.get(id);
        register(id, new Enemy(type.getName(), type, TEMPLATE_LEVEL, ai, skills.getAll(type.getSkillIds())));
    }
}
