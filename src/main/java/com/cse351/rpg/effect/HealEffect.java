package com.cse351.rpg.effect;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Unit;

/**
 * Heals the target by a share of its own max HP and publishes HEALED with the HP actually
 * restored. A knocked-out target cannot be healed: it needs a ReviveEffect.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class HealEffect implements Effect {

    private static final double MIN_PERCENT = 0.0;

    private final double percentOfMaxHp;

    /** @param percentOfMaxHp share of the target's max HP to restore, 0 or more (0.4 = 40%) */
    public HealEffect(double percentOfMaxHp) {
        this.percentOfMaxHp = Math.max(MIN_PERCENT, percentOfMaxHp);
    }

    @Override
    public void apply(Unit user, Unit target, BattleContext ctx) {
        if (target.isKnockedOut()) {
            return;
        }
        int before = target.getCurrentHp();
        target.heal((int) Math.round(target.getMaxHp() * percentOfMaxHp));
        int healed = target.getCurrentHp() - before;
        String message = healed > 0
                ? target.getName() + " recovers " + healed + " HP."
                : target.getName() + " is already at full HP.";
        ctx.getEventBus().publish(new GameEvent(EventType.HEALED, message, target, healed));
    }
}
