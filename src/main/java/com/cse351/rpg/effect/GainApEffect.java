package com.cse351.rpg.effect;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Unit;

import java.util.Objects;

/**
 * Gives the user AP back when the condition holds for the target, for example +2 AP when the
 * target is marked. The AP is capped at Unit.MAX_AP. Publishes AP_CHANGED with the AP actually
 * gained, and nothing when no AP was gained.
 * <p>
 * Effects run in order, and a hit pops a Mark. So for TARGET_MARKED, put this effect before the
 * DamageEffect in the skill's list, or the mark will already be gone when the condition is checked.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class GainApEffect implements Effect {

    private final int amount;
    private final ApCondition condition;

    /**
     * @param amount    AP the user gains when the condition is met
     * @param condition what must be true of the target
     */
    public GainApEffect(int amount, ApCondition condition) {
        this.amount = amount;
        this.condition = Objects.requireNonNull(condition, "condition");
    }

    @Override
    public void apply(Unit user, Unit target, BattleContext ctx) {
        if (user.isKnockedOut() || !condition.isMet(target)) {
            return;
        }
        int before = user.getAp();
        user.gainAp(amount);
        int gained = user.getAp() - before;
        if (gained > 0) {
            String message = user.getName() + " gains " + gained + " AP.";
            ctx.getEventBus().publish(new GameEvent(EventType.AP_CHANGED, message, user, gained));
        }
    }
}
