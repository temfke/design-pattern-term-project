package com.cse351.rpg.action;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.Unit;

/**
 * Command that makes a unit perform a normal physical attack on a target.
 *
 * The damage comes from the user's attack power (the weapon for a hero),
 * and the attack gives the user +1 AP afterwards.
 * Pattern: Command, role: ConcreteCommand.
 */
public class AttackAction implements BattleAction {
    // AP the user gains after attacking
    public static final int AP_GAIN = 1;

    // The unit that attacks
    private final Unit user;
    // The unit that is attacked
    private final Unit target;

    /**
     * Creates an attack action.
     *
     * @param user   the attacking unit
     * @param target the unit being attacked
     */
    public AttackAction(Unit user, Unit target) {
        this.user = user;
        this.target = target;
    }

    /** Returns the action's name, shown in the combat log. */
    @Override
    public String getName() {
        return "attacks " + target.getName();
    }

    /** Returns the unit that performs this action. */
    @Override
    public Unit getUser() {
        return user;
    }

    /**
     * Deals physical damage to the target, then gives the user AP.
     * Damage goes through ctx.dealDamage, so weaknesses, resistances and
     * statuses are applied by the battle.
     *
     * @param ctx the battle context
     */
    @Override
    public void execute(BattleContext ctx) {
        int power = user.getAttackPower(DamageType.PHYSICAL);
        ctx.dealDamage(user, target, DamageType.PHYSICAL, power);
        user.gainAp(AP_GAIN);
    }
}
