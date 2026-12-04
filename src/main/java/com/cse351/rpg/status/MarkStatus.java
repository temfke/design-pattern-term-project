package com.cse351.rpg.status;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;

/**
 * Raises the damage the unit takes: damage x (1 + extraDamage). It lasts a number of the owner's
 * turns. Re-applying keeps the bigger bonus and the longer duration.
 */
public class MarkStatus implements StatusEffect {

    private static final double MIN_EXTRA_DAMAGE = 0.0;

    private double extraDamage;
    private int turnsLeft;

    /**
     * @param extraDamage extra share of damage taken, 0 or more (0.25 = 25% more damage)
     * @param turns       how many of the owner's turns the mark lasts
     */
    public MarkStatus(double extraDamage, int turns) {
        this.extraDamage = Math.max(MIN_EXTRA_DAMAGE, extraDamage);
        this.turnsLeft = turns;
    }

    @Override
    public StatusKind getKind() {
        return StatusKind.MARK;
    }

    @Override
    public int modifyIncomingDamage(int damage, DamageType type) {
        return (int) Math.round(damage * (1 + extraDamage));
    }

    /** Counts down one turn. */
    @Override
    public void onTurnStart(Unit owner, BattleContext ctx) {
        turnsLeft--;
    }

    /** Keeps the bigger bonus and the longer duration of the two marks. */
    @Override
    public void stackWith(StatusEffect other) {
        if (other instanceof MarkStatus mark) {
            extraDamage = Math.max(extraDamage, mark.extraDamage);
            turnsLeft = Math.max(turnsLeft, mark.turnsLeft);
        }
    }

    @Override
    public boolean isExpired() {
        return turnsLeft <= 0;
    }

    public double getExtraDamage() {
        return extraDamage;
    }

    public int getTurnsLeft() {
        return turnsLeft;
    }
}
