package com.cse351.rpg.core;

import java.util.List;

/**
 * A skill such as Fire Slash: an AP cost, a target type and a list of effects run in order,
 * plus its unlock cost in skill points and the ids of the skills it requires. One Skill
 * object per id is shared by every unit that has it.
 * Pattern: Flyweight, role: Flyweight. Its effects are Strategy objects.
 */
public class Skill {

    private final String id;
    private final String name;
    private final String description;
    private final int apCost;
    private final TargetType targetType;
    private final List<Effect> effects;
    private final int unlockCost;
    private final List<String> requires;

    /**
     * @param id          unique id, for example skill.fire_slash
     * @param name        name shown in the Skills menu
     * @param description short text shown in the skill tree
     * @param apCost      AP spent each time the skill is used
     * @param targetType  who the skill can be aimed at
     * @param effects     effects applied to each target, in this order
     * @param unlockCost  skill points needed to unlock it
     * @param requires    ids of the skills that must be unlocked first
     */
    public Skill(String id, String name, String description, int apCost, TargetType targetType,
                 List<Effect> effects, int unlockCost, List<String> requires) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.apCost = apCost;
        this.targetType = targetType;
        this.effects = List.copyOf(effects);
        this.unlockCost = unlockCost;
        this.requires = List.copyOf(requires);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getApCost() {
        return apCost;
    }

    public TargetType getTargetType() {
        return targetType;
    }

    public int getUnlockCost() {
        return unlockCost;
    }

    /** Returns the ids of the skills that must be unlocked before this one. */
    public List<String> getRequires() {
        return requires;
    }

    /** Returns true if the user is not knocked out and has enough AP for this skill. */
    public boolean canUse(Unit user) {
        return !user.isKnockedOut() && user.getAp() >= apCost;
    }

    /**
     * Applies every effect, in order, to each target. It does not spend AP:
     * UseSkillAction spends the AP cost before calling this.
     */
    public void use(Unit user, List<Unit> targets, BattleContext ctx) {
        for (Unit target : List.copyOf(targets)) {
            for (Effect effect : effects) {
                effect.apply(user, target, ctx);
            }
        }
    }
}
