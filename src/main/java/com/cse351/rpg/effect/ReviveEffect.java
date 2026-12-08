package com.cse351.rpg.effect;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.state.NormalState;

/**
 * Brings a knocked-out ally back with a share of its max HP. Unit.revive() only gives the HP
 * back, so this effect then sets NormalState and publishes UNIT_REVIVED. It does nothing to a
 * unit that is still standing.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class ReviveEffect implements Effect {

    private static final double MIN_PERCENT = 0.0;

    private final double hpPercent;

    /** @param hpPercent share of max HP the target comes back with (0.3 = 30%); revive() gives at least 1 HP */
    public ReviveEffect(double hpPercent) {
        this.hpPercent = Math.max(MIN_PERCENT, hpPercent);
    }

    @Override
    public void apply(Unit user, Unit target, BattleContext ctx) {
        if (!target.isKnockedOut()) {
            return;
        }
        target.revive(hpPercent);
        target.setState(new NormalState());
        int hp = target.getCurrentHp();
        String message = target.getName() + " is revived with " + hp + " HP!";
        ctx.getEventBus().publish(new GameEvent(EventType.UNIT_REVIVED, message, target, hp));
    }
}
