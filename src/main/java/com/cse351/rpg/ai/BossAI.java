package com.cse351.rpg.ai;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.EnemyAI;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.Unit;

import java.util.Comparator;
import java.util.Optional;

/**
 * A two-phase boss. At or above half HP it behaves like its calm strategy. Below half HP it is
 * enraged: it uses the most expensive skill it can afford on the weakest hero, and builds AP with
 * normal attacks when it cannot afford any.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class BossAI implements EnemyAI {

    /** The boss is enraged once its HP falls below this share of its max HP. */
    private static final double ENRAGE_AT = 0.5;

    private final EnemyAI calm;

    public BossAI() {
        this(new RandomAI());
    }

    /** @param calm strategy used while the boss is not enraged */
    public BossAI(EnemyAI calm) {
        this.calm = calm;
    }

    @Override
    public BattleAction chooseAction(Unit self, BattleContext ctx) {
        if (!isEnraged(self)) {
            return calm.chooseAction(self, ctx);
        }
        Unit target = AiMoves.weakestOpponent(self, ctx);
        Optional<Skill> strongest = AiMoves.usableSkills(self, ctx).stream()
                .max(Comparator.comparingInt(Skill::getApCost));
        return strongest.map(skill -> AiMoves.useSkill(self, skill, ctx, units -> target))
                .orElseGet(() -> AiMoves.attack(self, target));
    }

    private static boolean isEnraged(Unit self) {
        return self.getCurrentHp() < self.getMaxHp() * ENRAGE_AT;
    }
}
