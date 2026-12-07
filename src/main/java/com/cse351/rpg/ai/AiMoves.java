package com.cse351.rpg.ai;

import com.cse351.rpg.action.AttackAction;
import com.cse351.rpg.action.UseSkillAction;
import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.core.Unit;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Targeting rules the enemy AI strategies share: who is standing, which skills can be used now
 * and which units a skill hits. Target types are read from the enemy's point of view.
 */
final class AiMoves {

    private AiMoves() {
    }

    static List<Unit> livingOpponents(Unit self, BattleContext ctx) {
        return ctx.opponentsOf(self).stream().filter(unit -> !unit.isKnockedOut()).toList();
    }

    /** Returns the living opponent with the lowest HP. */
    static Unit weakestOpponent(Unit self, BattleContext ctx) {
        return livingOpponents(self, ctx).stream()
                .min(Comparator.comparingInt(Unit::getCurrentHp))
                .orElseThrow(() -> new IllegalStateException("No opponent is standing"));
    }

    /** Returns the skills the enemy can afford and that have at least one valid target. */
    static List<Skill> usableSkills(Unit self, BattleContext ctx) {
        return self.getSkills().stream()
                .filter(skill -> skill.canUse(self) && !candidates(skill.getTargetType(), self, ctx).isEmpty())
                .toList();
    }

    /** Builds a normal attack on the target. */
    static BattleAction attack(Unit self, Unit target) {
        return new AttackAction(self, target);
    }

    /**
     * Builds a skill command. Group skills hit every candidate; single-target skills hit the one
     * the picker chooses from the candidates.
     */
    static BattleAction useSkill(Unit self, Skill skill, BattleContext ctx, Function<List<Unit>, Unit> picker) {
        List<Unit> candidates = candidates(skill.getTargetType(), self, ctx);
        List<Unit> targets = switch (skill.getTargetType()) {
            case ALL_ENEMIES, ALL_ALLIES, SELF -> candidates;
            case SINGLE_ENEMY, SINGLE_ALLY, KNOCKED_OUT_ALLY -> List.of(picker.apply(candidates));
        };
        return new UseSkillAction(self, skill, targets);
    }

    private static List<Unit> candidates(TargetType type, Unit self, BattleContext ctx) {
        return switch (type) {
            case SINGLE_ENEMY, ALL_ENEMIES -> livingOpponents(self, ctx);
            case SINGLE_ALLY, ALL_ALLIES -> ctx.alliesOf(self).stream().filter(u -> !u.isKnockedOut()).toList();
            case KNOCKED_OUT_ALLY -> ctx.alliesOf(self).stream().filter(Unit::isKnockedOut).toList();
            case SELF -> List.of(self);
        };
    }
}
