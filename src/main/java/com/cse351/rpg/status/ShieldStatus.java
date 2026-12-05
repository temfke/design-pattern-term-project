package com.cse351.rpg.status;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;

/**
 * Cuts the damage the unit takes by a share: damage x (1 - reduction). It lasts a number of the
 * owner's turns. Re-applying keeps the stronger reduction and the longer duration.
 */
public class ShieldStatus implements StatusEffect {

    private static final double MIN_REDUCTION = 0.0;
    private static final double MAX_REDUCTION = 1.0;

    private double reduction;
    private int turnsLeft;

    /**
     * @param reduction share of damage blocked, from 0 to 1 (0.3 = 30% less damage)
     * @param turns     how many of the owner's turns the shield lasts
     */
    public ShieldStatus(double reduction, int turns) {
        this.reduction = Math.clamp(reduction, MIN_REDUCTION, MAX_REDUCTION);
        this.turnsLeft = turns;
    }

    @Override
    public StatusKind getKind() {
        return StatusKind.SHIELD;
    }

    @Override
    public int modifyIncomingDamage(int damage, DamageType type) {
        return (int) Math.round(damage * (1 - reduction));
    }

    /** Counts down one turn. */
    @Override
    public void onTurnStart(Unit owner, BattleContext ctx) {
        turnsLeft--;
    }

    /** Keeps the stronger reduction and the longer duration of the two shields. */
    @Override
    public void stackWith(StatusEffect other) {
        if (other instanceof ShieldStatus shield) {
            reduction = Math.max(reduction, shield.reduction);
            turnsLeft = Math.max(turnsLeft, shield.turnsLeft);
        }
    }

    @Override
    public boolean isExpired() {
        return turnsLeft <= 0;
    }

    public double getReduction() {
        return reduction;
    }

    public int getTurnsLeft() {
        return turnsLeft;
    }
}
