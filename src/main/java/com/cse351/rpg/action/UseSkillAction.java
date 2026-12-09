package com.cse351.rpg.action;

import java.util.List;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.Unit;

/**
 * Command that makes a unit use one of its skills on the chosen targets.
 *
 * It spends the skill's AP cost first and only then lets the skill apply
 * its effects, because Skill.use() never spends AP itself.
 * Pattern: Command, role: ConcreteCommand.
 */
public class UseSkillAction implements BattleAction {
    // The unit using the skill
    private final Unit user;
    // The skill being used
    private final Skill skill;
    // The units the skill is used on (already chosen by target type)
    private final List<Unit> targets;

    /**
     * Creates a skill action.
     *
     * @param user    the unit using the skill
     * @param skill   the skill to use
     * @param targets the units the skill is used on
     */
    public UseSkillAction(Unit user, Skill skill, List<Unit> targets) {
        this.user = user;
        this.skill = skill;
        this.targets = List.copyOf(targets);
    }

    /** Returns the action's name, shown in the combat log. */
    @Override
    public String getName() {
        return "uses skill " + skill.getName();
    }

    /** Returns the unit that performs this action. */
    @Override
    public Unit getUser() {
        return user;
    }

    /**
     * Spends the AP cost, then applies the skill to the targets.
     * Does nothing if the user cannot afford the skill.
     *
     * @param ctx the battle context
     */
    @Override
    public void execute(BattleContext ctx) {
        if (user.spendAp(skill.getApCost())) {
            skill.use(user, targets, ctx);
        }
    }
}
