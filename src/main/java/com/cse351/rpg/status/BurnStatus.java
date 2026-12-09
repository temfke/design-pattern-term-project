package com.cse351.rpg.status;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;

/**
 * Deals HP_PERCENT_PER_STACK of the owner's max HP as fire damage per stack at the start of each
 * of its turns. Defense does not lower it, but the fire affinity and Shield do apply. A burn tick is
 * not an attack, so it neither uses nor pops a Mark. Re-applying adds stacks, up to MAX_STACKS, and
 * resets the turns.
 */
public class BurnStatus implements StatusEffect {

    public static final int MAX_STACKS = 3;
    public static final double HP_PERCENT_PER_STACK = 0.05;

    private static final int MIN_STACKS = 1;
    /** A burn tick always deals at least this much before the affinity. */
    private static final int MIN_DAMAGE = 1;

    private int stacks;
    private int turnsLeft;

    /**
     * @param stacks how many stacks it starts with, from 1 to MAX_STACKS
     * @param turns  how many of the owner's turns it burns
     */
    public BurnStatus(int stacks, int turns) {
        this.stacks = Math.clamp(stacks, MIN_STACKS, MAX_STACKS);
        this.turnsLeft = turns;
    }

    @Override
    public StatusKind getKind() {
        return StatusKind.BURN;
    }

    /** Burn does not change other incoming damage. */
    @Override
    public int modifyIncomingDamage(int damage, DamageType type) {
        return damage;
    }

    /** Burns the owner, publishes DAMAGE_DEALT and counts down one turn. */
    @Override
    public void onTurnStart(Unit owner, BattleContext ctx) {
        if (!owner.isKnockedOut()) {
            int dealt = owner.takeDamage(burnDamage(owner));
            String message = owner.getName() + " takes " + dealt + " fire damage from Burn ("
                    + stacks + (stacks == 1 ? " stack)." : " stacks).");
            ctx.getEventBus().publish(new GameEvent(EventType.DAMAGE_DEALT, message, owner, dealt));
        }
        turnsLeft--;
    }

    /** Adds the other burn's stacks, up to MAX_STACKS, and resets the turns to the other burn's turns. */
    @Override
    public void stackWith(StatusEffect other) {
        if (other instanceof BurnStatus burn) {
            stacks = Math.min(MAX_STACKS, stacks + burn.stacks);
            turnsLeft = burn.turnsLeft;
        }
    }

    @Override
    public boolean isExpired() {
        return turnsLeft <= 0;
    }

    public int getStacks() {
        return stacks;
    }

    public int getTurnsLeft() {
        return turnsLeft;
    }

    private int burnDamage(Unit owner) {
        double raw = Math.max(MIN_DAMAGE, owner.getMaxHp() * HP_PERCENT_PER_STACK * stacks);
        int damage = (int) Math.round(raw * owner.getAffinity(DamageType.FIRE).getMultiplier());
        for (StatusEffect status : owner.getStatuses()) {
            if (status != this && status.getKind() != StatusKind.MARK && !status.isExpired()) {
                damage = status.modifyIncomingDamage(damage, DamageType.FIRE);
            }
        }
        return Math.max(0, damage);
    }
}
