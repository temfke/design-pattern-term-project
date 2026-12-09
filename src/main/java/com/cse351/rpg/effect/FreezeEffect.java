package com.cse351.rpg.effect;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.state.FrozenState;

/**
 * Freezes the target: sets FrozenState, so it skips its next turns. Freezing a frozen unit
 * starts the count again. Freeze is a state, not a status, but it publishes STATUS_APPLIED so
 * the combat log shows it. A knocked-out target cannot be frozen.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class FreezeEffect implements Effect {

    private final int turns;

    /** @param turns how many of the target's turns it skips; FrozenState makes it at least 1 */
    public FreezeEffect(int turns) {
        this.turns = turns;
    }

    @Override
    public void apply(Unit user, Unit target, BattleContext ctx) {
        if (target.isKnockedOut()) {
            return;
        }
        FrozenState frozen = new FrozenState(turns);
        target.setState(frozen);
        int turnsLeft = frozen.getTurnsLeft();
        String message = target.getName() + " is frozen for " + turnsLeft + (turnsLeft == 1 ? " turn." : " turns.");
        ctx.getEventBus().publish(new GameEvent(EventType.STATUS_APPLIED, message, target, turnsLeft));
    }
}
