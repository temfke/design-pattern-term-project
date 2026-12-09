package com.cse351.rpg.effect;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Unit;

import java.util.Locale;
import java.util.Objects;

/**
 * Gives the target a buff or debuff (Powerful, Powerless, Defenceless) for a number of turns.
 * Unit.applyBuff() keeps the longer duration and rebuilds the stats. Publishes BUFF_APPLIED.
 * A knocked-out target gets nothing.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class ApplyBuffEffect implements Effect {

    private final BuffType buff;
    private final int turns;

    /**
     * @param buff  the buff or debuff to give
     * @param turns how many of the target's turns it lasts
     */
    public ApplyBuffEffect(BuffType buff, int turns) {
        this.buff = Objects.requireNonNull(buff, "buff");
        this.turns = turns;
    }

    @Override
    public void apply(Unit user, Unit target, BattleContext ctx) {
        if (target.isKnockedOut() || turns <= 0) {
            return;
        }
        target.applyBuff(buff, turns);
        String message = target.getName() + " is " + buff.name().toLowerCase(Locale.ROOT)
                + " for " + turns + (turns == 1 ? " turn." : " turns.");
        ctx.getEventBus().publish(new GameEvent(EventType.BUFF_APPLIED, message, target, turns));
    }
}
