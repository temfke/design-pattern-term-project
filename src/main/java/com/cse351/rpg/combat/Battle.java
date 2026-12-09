package com.cse351.rpg.combat;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.TurnOrderStrategy;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitState;
import com.cse351.rpg.state.KnockedOutState;
import com.cse351.rpg.state.NormalState;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Runs one battle round by round until one side is knocked out. Each round the living units act
 * once, in the order its TurnOrderStrategy gives. It asks each unit for a BattleAction and
 * executes it, without knowing whether the command came from the player or an enemy AI.
 * Pattern: Strategy, role: Context (turn order). Pattern: Command, role: Invoker.
 */
public class Battle {

    private final TurnOrderStrategy turnOrder;
    private final PlayerInput input;
    private final EventBus eventBus;

    /** Creates a battle that orders turns by Dexterity. */
    public Battle(PlayerInput input, EventBus eventBus) {
        this(new DexterityTurnOrder(), input, eventBus);
    }

    public Battle(TurnOrderStrategy turnOrder, PlayerInput input, EventBus eventBus) {
        this.turnOrder = turnOrder;
        this.input = input;
        this.eventBus = eventBus;
    }

    /** Fights the party against the enemies until one side is knocked out and returns who won. */
    public BattleResult run(List<Unit> party, List<Unit> enemies, Inventory inventory) {
        SimpleBattleContext ctx = new SimpleBattleContext(party, enemies, inventory, eventBus);
        prepareUnits(ctx);
        publish(EventType.BATTLE_STARTED, "The battle begins!", null, 0);
        while (!isOver(ctx)) {
            playRound(ctx);
        }
        return finish(ctx);
    }

    /** Gives every unit NormalState and START_AP. A unit that comes in at 0 HP starts knocked out. */
    private void prepareUnits(BattleContext ctx) {
        for (Unit unit : allUnits(ctx)) {
            unit.setState(unit.getCurrentHp() > 0 ? new NormalState() : new KnockedOutState());
            unit.resetAp();
        }
    }

    /** Lets every living unit act once, in turn order. Stops as soon as the battle is over. */
    private void playRound(BattleContext ctx) {
        for (Unit unit : turnOrder.order(livingUnits(ctx))) {
            if (unit.isKnockedOut()) {
                continue;
            }
            takeTurn(unit, ctx);
            if (isOver(ctx)) {
                return;
            }
            if (!unit.isKnockedOut()) {
                endTurn(unit, ctx);
            }
            if (isOver(ctx)) {
                return;
            }
        }
    }

    /** Runs the unit's statuses, then lets it act if its state allows it. */
    private void takeTurn(Unit unit, BattleContext ctx) {
        UnitState state = unit.getState();
        String message = state.canAct()
                ? "It is " + unit.getName() + "'s turn."
                : unit.getName() + " is " + state.getName().toLowerCase(Locale.ROOT) + " and skips the turn.";
        publish(EventType.TURN_STARTED, message, unit, unit.getAp());
        for (StatusEffect status : List.copyOf(unit.getStatuses())) {
            status.onTurnStart(unit, ctx);
        }
        knockOutFallen(ctx);
        if (!unit.isKnockedOut() && state.canAct()) {
            act(unit, ctx);
        }
    }

    /** Asks the unit for its command and executes it. */
    private void act(Unit unit, BattleContext ctx) {
        BattleAction action = unit.decideAction(ctx, input);
        if (action == null) {
            return;
        }
        publish(EventType.ACTION_USED, unit.getName() + " " + action.getName() + ".", unit, 0);
        action.execute(ctx);
        knockOutFallen(ctx);
    }

    /** Counts down buffs, lets the state react, drops expired statuses and knocks out fallen units. */
    private void endTurn(Unit unit, BattleContext ctx) {
        tickBuffs(unit);
        unit.getState().onTurnEnd(unit);
        removeExpiredStatuses(unit);
        knockOutFallen(ctx);
    }

    /** Ticks the unit's buffs and publishes BUFF_EXPIRED for each one that ran out. */
    private void tickBuffs(Unit unit) {
        Set<BuffType> before = unit.getBuffs().isEmpty()
                ? EnumSet.noneOf(BuffType.class)
                : EnumSet.copyOf(unit.getBuffs().keySet());
        unit.tickBuffs();
        for (BuffType buff : before) {
            if (!unit.getBuffs().containsKey(buff)) {
                String name = buff.name().toLowerCase(Locale.ROOT);
                publish(EventType.BUFF_EXPIRED, unit.getName() + " is no longer " + name + ".", unit, 0);
            }
        }
    }

    /** Removes the unit's expired statuses and publishes STATUS_EXPIRED for each. */
    private void removeExpiredStatuses(Unit unit) {
        Iterator<StatusEffect> it = unit.getStatuses().iterator();
        while (it.hasNext()) {
            StatusEffect status = it.next();
            if (status.isExpired()) {
                it.remove();
                String kind = status.getKind().name().toLowerCase(Locale.ROOT);
                publish(EventType.STATUS_EXPIRED, unit.getName() + "'s " + kind + " wore off.", unit, 0);
            }
        }
    }

    /**
     * Puts every unit at 0 HP that is not yet knocked out into KnockedOutState, clears its
     * statuses and publishes UNIT_KNOCKED_OUT. For an enemy the event's amount is its XP reward.
     */
    private void knockOutFallen(BattleContext ctx) {
        for (Unit unit : allUnits(ctx)) {
            boolean alreadyOut = unit.getState() != null && unit.getState().isKnockedOut();
            if (unit.getCurrentHp() > 0 || alreadyOut) {
                continue;
            }
            unit.setState(new KnockedOutState());
            unit.getStatuses().clear();
            int xp = ctx.getEnemies().contains(unit) ? unit.getType().xpRewardAt(unit.getLevel()) : 0;
            publish(EventType.UNIT_KNOCKED_OUT, unit.getName() + " is knocked out!", unit, xp);
        }
    }

    /** Returns true once every hero or every enemy is knocked out. */
    private boolean isOver(BattleContext ctx) {
        return allKnockedOut(ctx.getHeroes()) || allKnockedOut(ctx.getEnemies());
    }

    /** Publishes the result. The party wins only if a hero is still standing. */
    private BattleResult finish(BattleContext ctx) {
        if (allKnockedOut(ctx.getEnemies()) && !allKnockedOut(ctx.getHeroes())) {
            publish(EventType.BATTLE_WON, "Victory!", null, 0);
            return BattleResult.WON;
        }
        publish(EventType.BATTLE_LOST, "The party has fallen.", null, 0);
        return BattleResult.LOST;
    }

    private static boolean allKnockedOut(List<Unit> units) {
        return units.stream().allMatch(Unit::isKnockedOut);
    }

    private static List<Unit> allUnits(BattleContext ctx) {
        List<Unit> units = new ArrayList<>(ctx.getHeroes());
        units.addAll(ctx.getEnemies());
        return units;
    }

    private static List<Unit> livingUnits(BattleContext ctx) {
        return allUnits(ctx).stream().filter(unit -> !unit.isKnockedOut()).toList();
    }

    private void publish(EventType type, String message, Unit source, int amount) {
        eventBus.publish(new GameEvent(type, message, source, amount));
    }
}
