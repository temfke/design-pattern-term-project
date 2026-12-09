package com.cse351.rpg.effect;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.status.StatusFactory;

import java.util.Objects;

/**
 * Puts a Shield, Mark or Burn on the target. The status is created through StatusFactory, so
 * skill data only names the kind, a value and a duration. Unit.addStatus() stacks it onto an
 * active status of the same kind. Publishes STATUS_APPLIED. A knocked-out target gets nothing.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class ApplyStatusEffect implements Effect {

    private static final StatusFactory FACTORY = new StatusFactory();

    private final StatusKind kind;
    private final double value;
    private final int turns;

    /**
     * @param kind  which status to apply
     * @param value the reduction for SHIELD, the extra damage for MARK, the stacks for BURN
     * @param turns how many of the target's turns it lasts; ignored for MARK
     */
    public ApplyStatusEffect(StatusKind kind, double value, int turns) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.value = value;
        this.turns = turns;
    }

    @Override
    public void apply(Unit user, Unit target, BattleContext ctx) {
        if (target.isKnockedOut()) {
            return;
        }
        target.addStatus(FACTORY.create(kind, value, turns));
        String message = target.getName() + " is " + describe(kind) + ".";
        ctx.getEventBus().publish(new GameEvent(EventType.STATUS_APPLIED, message, target, turns));
    }

    // How a unit with the status is described in the log, for example "Knight is shielded."
    private static String describe(StatusKind kind) {
        return switch (kind) {
            case SHIELD -> "shielded";
            case MARK -> "marked";
            case BURN -> "burning";
        };
    }
}
