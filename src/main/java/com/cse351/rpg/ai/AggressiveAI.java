package com.cse351.rpg.ai;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.EnemyAI;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.core.Unit;

import java.util.Comparator;
import java.util.Optional;

/**
 * Always goes for the living hero with the lowest HP, with its most expensive affordable attack
 * skill, or with a normal attack when it has none.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class AggressiveAI implements EnemyAI {

    @Override
    public BattleAction chooseAction(Unit self, BattleContext ctx) {
        Unit target = weakestHero(self, ctx);
        Optional<Skill> skill = AiMoves.usableSkills(self, ctx).stream()
                .filter(AggressiveAI::isOffensive)
                .max(Comparator.comparingInt(Skill::getApCost));
        return skill.map(chosen -> AiMoves.useSkill(self, chosen, ctx, units -> target))
                .orElseGet(() -> AiMoves.attack(self, target));
    }

    private Unit weakestHero(Unit self, BattleContext ctx) {
        return AiMoves.weakestOpponent(self, ctx);
    }

    private static boolean isOffensive(Skill skill) {
        return skill.getTargetType() == TargetType.SINGLE_ENEMY || skill.getTargetType() == TargetType.ALL_ENEMIES;
    }
}
