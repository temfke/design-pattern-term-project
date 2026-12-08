package com.cse351.rpg.effect;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.Unit;

import java.util.Objects;

/**
 * Hits the target for the user's attack power of one damage type times a multiplier. The damage
 * formula (defense, affinity, Shield and Mark) runs in ctx.dealDamage, which also publishes
 * DAMAGE_DEALT. A knocked-out target takes no damage.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class DamageEffect implements Effect {

    private static final double MIN_MULTIPLIER = 0.0;

    private final DamageType type;
    private final double multiplier;

    /**
     * @param type       the damage type, which picks the target's affinity
     * @param multiplier share of the user's attack power, 0 or more (1.2 = 120%)
     */
    public DamageEffect(DamageType type, double multiplier) {
        this.type = Objects.requireNonNull(type, "type");
        this.multiplier = Math.max(MIN_MULTIPLIER, multiplier);
    }

    @Override
    public void apply(Unit user, Unit target, BattleContext ctx) {
        if (target.isKnockedOut()) {
            return;
        }
        int power = (int) Math.round(user.getAttackPower(type) * multiplier);
        ctx.dealDamage(user, target, type, power);
    }
}
