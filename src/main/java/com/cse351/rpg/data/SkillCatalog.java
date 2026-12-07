package com.cse351.rpg.data;

import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.effect.ApCondition;
import com.cse351.rpg.effect.ApplyBuffEffect;
import com.cse351.rpg.effect.ApplyStatusEffect;
import com.cse351.rpg.effect.DamageEffect;
import com.cse351.rpg.effect.FreezeEffect;
import com.cse351.rpg.effect.GainApEffect;
import com.cse351.rpg.effect.HealEffect;
import com.cse351.rpg.effect.ReviveEffect;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates every skill once and hands out the same shared object for an id, to heroes' skill trees
 * and enemies alike. A skill is data: a cost, a target type and a list of effects.
 * Pattern: Flyweight, role: FlyweightFactory.
 */
public class SkillCatalog {

    private static final int AP_CHEAP = 1;
    private static final int AP_LIGHT = 2;
    private static final int AP_MEDIUM = 3;
    private static final int AP_HEAVY = 4;
    private static final int AP_ULTIMATE = 5;

    private static final int BASIC_UNLOCK = 1;
    private static final int ADVANCED_UNLOCK = 2;

    private static final double SPREAD_HIT = 1.1;
    private static final double WEAK_SPREAD_HIT = 0.8;
    private static final double LIGHT_HIT = 1.2;
    private static final double SOLID_HIT = 1.5;
    private static final double HEAVY_HIT = 1.8;
    private static final double FINISHER_HIT = 2.2;

    private static final double SINGLE_HEAL = 0.4;
    private static final double GROUP_HEAL = 0.25;
    private static final double REVIVE_HP = 0.4;

    private static final double SELF_SHIELD = 0.4;
    private static final double PARTY_SHIELD = 0.25;
    private static final double MARK_BONUS = 0.4;
    private static final double ONE_BURN_STACK = 1;
    private static final int BURN_TURNS = 3;
    private static final int SHIELD_TURNS = 2;
    private static final int BUFF_TURNS = 3;
    private static final int DEBUFF_TURNS = 2;
    private static final int FREEZE_TURNS = 1;

    private static final int SMALL_REFUND = 2;
    private static final int BIG_REFUND = 3;

    private final Map<String, Skill> skills = new LinkedHashMap<>();

    /** Creates a catalog that already holds every skill of the game. */
    public SkillCatalog() {
        addKnightSkills();
        addPyromancerSkills();
        addClericSkills();
        addRangerSkills();
        addPaladinSkills();
        addEnemySkills();
    }

    /** Returns the one shared Skill with this id. */
    public Skill get(String id) {
        Skill skill = skills.get(id);
        if (skill == null) {
            throw new IllegalArgumentException("Unknown skill: " + id);
        }
        return skill;
    }

    /** Returns the shared skills for the ids, in the same order. */
    public List<Skill> getAll(List<String> ids) {
        return ids.stream().map(this::get).toList();
    }

    /** Returns every skill in the game. */
    public List<Skill> all() {
        return List.copyOf(skills.values());
    }

    private void addKnightSkills() {
        add("skill.slash", "Power Slash", "A heavy physical cut.",
                AP_LIGHT, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                hit(DamageType.PHYSICAL, SOLID_HIT));
        add("skill.guard", "Guard", "Shield yourself against incoming damage.",
                AP_CHEAP, TargetType.SELF, BASIC_UNLOCK, List.of(),
                status(StatusKind.SHIELD, SELF_SHIELD, SHIELD_TURNS));
        add("skill.sunder", "Sunder", "Hit and leave the target Defenceless.",
                AP_MEDIUM, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of("skill.slash"),
                hit(DamageType.PHYSICAL, LIGHT_HIT),
                new ApplyBuffEffect(BuffType.DEFENCELESS, DEBUFF_TURNS));
        add("skill.war_cry", "War Cry", "Make your whole side Powerful.",
                AP_MEDIUM, TargetType.ALL_ALLIES, ADVANCED_UNLOCK, List.of("skill.guard"),
                new ApplyBuffEffect(BuffType.POWERFUL, BUFF_TURNS));
    }

    private void addPyromancerSkills() {
        add("skill.fireball", "Fireball", "Fire damage that leaves a Burn.",
                AP_LIGHT, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                hit(DamageType.FIRE, LIGHT_HIT),
                status(StatusKind.BURN, ONE_BURN_STACK, BURN_TURNS));
        add("skill.kindle", "Kindle", "Mark the target so the next hit hurts more.",
                AP_CHEAP, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                status(StatusKind.MARK, MARK_BONUS, BURN_TURNS));
        add("skill.combust", "Combust", "Big fire hit. Refunds AP if the target is burning.",
                AP_MEDIUM, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of("skill.fireball"),
                new GainApEffect(SMALL_REFUND, ApCondition.TARGET_BURNING),
                hit(DamageType.FIRE, HEAVY_HIT));
        add("skill.flame_wave", "Flame Wave", "Burn every enemy.",
                AP_HEAVY, TargetType.ALL_ENEMIES, ADVANCED_UNLOCK, List.of("skill.combust"),
                hit(DamageType.FIRE, SPREAD_HIT),
                status(StatusKind.BURN, ONE_BURN_STACK, BURN_TURNS));
    }

    private void addClericSkills() {
        add("skill.heal", "Heal", "Restore an ally's HP.",
                AP_LIGHT, TargetType.SINGLE_ALLY, BASIC_UNLOCK, List.of(),
                new HealEffect(SINGLE_HEAL));
        add("skill.smite", "Smite", "A bolt of electric damage.",
                AP_LIGHT, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                hit(DamageType.ELECTRIC, SOLID_HIT));
        add("skill.revive", "Revive", "Bring a knocked-out ally back.",
                AP_HEAVY, TargetType.KNOCKED_OUT_ALLY, BASIC_UNLOCK, List.of(),
                new ReviveEffect(REVIVE_HP));
        add("skill.group_heal", "Group Heal", "Restore HP to every ally.",
                AP_HEAVY, TargetType.ALL_ALLIES, ADVANCED_UNLOCK, List.of("skill.heal"),
                new HealEffect(GROUP_HEAL));
    }

    private void addRangerSkills() {
        // The Mark goes on after the hit, because a hit pops it.
        add("skill.mark_shot", "Mark Shot", "A light shot that Marks the target.",
                AP_CHEAP, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                hit(DamageType.PHYSICAL, WEAK_SPREAD_HIT),
                status(StatusKind.MARK, MARK_BONUS, BURN_TURNS));
        // The AP check runs before the hit, for the same reason.
        add("skill.piercing_arrow", "Piercing Arrow", "Strong shot. Refunds AP against a Marked target.",
                AP_LIGHT, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of("skill.mark_shot"),
                new GainApEffect(SMALL_REFUND, ApCondition.TARGET_MARKED),
                hit(DamageType.PHYSICAL, SOLID_HIT));
        add("skill.frost_bolt", "Frost Bolt", "Ice damage that freezes the target.",
                AP_MEDIUM, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                hit(DamageType.ICE, LIGHT_HIT),
                new FreezeEffect(FREEZE_TURNS));
        add("skill.volley", "Volley", "Arrows on every enemy.",
                AP_HEAVY, TargetType.ALL_ENEMIES, ADVANCED_UNLOCK, List.of("skill.piercing_arrow"),
                hit(DamageType.PHYSICAL, SPREAD_HIT));
    }

    private void addPaladinSkills() {
        add("skill.holy_strike", "Holy Strike", "A charged electric blow.",
                AP_LIGHT, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                hit(DamageType.ELECTRIC, SOLID_HIT));
        add("skill.aegis", "Aegis", "Shield your whole side.",
                AP_MEDIUM, TargetType.ALL_ALLIES, BASIC_UNLOCK, List.of(),
                status(StatusKind.SHIELD, PARTY_SHIELD, SHIELD_TURNS));
        add("skill.execute", "Execute", "Finishing blow. Refunds AP if it knocks the target out.",
                AP_MEDIUM, TargetType.SINGLE_ENEMY, ADVANCED_UNLOCK, List.of("skill.holy_strike"),
                hit(DamageType.PHYSICAL, FINISHER_HIT),
                new GainApEffect(BIG_REFUND, ApCondition.TARGET_KNOCKED_OUT));
    }

    private void addEnemySkills() {
        add("skill.bite", "Bite", "A vicious bite.",
                AP_LIGHT, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                hit(DamageType.PHYSICAL, SOLID_HIT));
        add("skill.crush", "Crush", "A slow, crushing blow.",
                AP_HEAVY, TargetType.SINGLE_ENEMY, BASIC_UNLOCK, List.of(),
                hit(DamageType.PHYSICAL, HEAVY_HIT));
        add("skill.frost_nova", "Frost Nova", "Ice damage to every enemy.",
                AP_ULTIMATE, TargetType.ALL_ENEMIES, ADVANCED_UNLOCK, List.of(),
                hit(DamageType.ICE, SPREAD_HIT));
        add("skill.thunderclap", "Thunderclap", "Electric damage to every enemy.",
                AP_HEAVY, TargetType.ALL_ENEMIES, ADVANCED_UNLOCK, List.of(),
                hit(DamageType.ELECTRIC, WEAK_SPREAD_HIT));
        add("skill.cataclysm", "Cataclysm", "Fire rains on every enemy and weakens them.",
                AP_ULTIMATE, TargetType.ALL_ENEMIES, ADVANCED_UNLOCK, List.of(),
                hit(DamageType.FIRE, SPREAD_HIT),
                new ApplyBuffEffect(BuffType.POWERLESS, DEBUFF_TURNS));
    }

    private void add(String id, String name, String description, int apCost, TargetType targetType,
                     int unlockCost, List<String> requires, Effect... effects) {
        Skill skill = new Skill(id, name, description, apCost, targetType, List.of(effects), unlockCost, requires);
        if (skills.putIfAbsent(id, skill) != null) {
            throw new IllegalStateException("Skill defined twice: " + id);
        }
    }

    private static Effect hit(DamageType type, double multiplier) {
        return new DamageEffect(type, multiplier);
    }

    private static Effect status(StatusKind kind, double value, int turns) {
        return new ApplyStatusEffect(kind, value, turns);
    }
}
