package com.cse351.rpg.status;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;

/**
 * Raises the damage of the next hit the unit takes: damage x (1 + extraDamage). The mark stays
 * until a hit pops it, so it boosts only that one hit. A unit has only one mark: re-applying while
 * it is active changes nothing, and a popped mark can be re-applied.
 */
public class MarkStatus implements StatusEffect {

    private static final double MIN_EXTRA_DAMAGE = 0.0;

    private double extraDamage;
    /**
     * True once a hit has used the mark. The battle removes used-up statuses only at the end of the
     * owner's turn, so until then this flag makes the mark count as gone.
     */
    private boolean popped;

    /** @param extraDamage extra share of damage taken, 0 or more (0.25 = 25% more damage) */
    public MarkStatus(double extraDamage) {
        this.extraDamage = Math.max(MIN_EXTRA_DAMAGE, extraDamage);
    }

    @Override
    public StatusKind getKind() {
        return StatusKind.MARK;
    }

    /** Boosts this hit and pops the mark. Once popped, it leaves damage unchanged. */
    @Override
    public int modifyIncomingDamage(int damage, DamageType type) {
        if (popped) {
            return damage;
        }
        popped = true;
        return (int) Math.round(damage * (1 + extraDamage));
    }

    /** A mark does not count down: it waits for a hit. */
    @Override
    public void onTurnStart(Unit owner, BattleContext ctx) {
        // Nothing happens at turn start.
    }

    /**
     * Marks never stack: a new mark is ignored while this one is active. If this one has already
     * popped, it takes the new mark's bonus, because the battle has not removed it yet.
     */
    @Override
    public void stackWith(StatusEffect other) {
        if (other instanceof MarkStatus mark && popped) {
            extraDamage = mark.extraDamage;
            popped = false;
        }
    }

    /** Returns true once a hit has popped the mark. */
    @Override
    public boolean isExpired() {
        return popped;
    }

    public double getExtraDamage() {
        return extraDamage;
    }
}
