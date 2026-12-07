package com.cse351.rpg.ai;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.EnemyAI;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.Unit;

import java.util.List;
import java.util.Random;

/**
 * Picks at random between a normal attack and every skill it can use, then picks a random target.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class RandomAI implements EnemyAI {

    private final Random random;

    public RandomAI() {
        this(new Random());
    }

    /** @param random source of the choices; pass a seeded one for repeatable battles */
    public RandomAI(Random random) {
        this.random = random;
    }

    @Override
    public BattleAction chooseAction(Unit self, BattleContext ctx) {
        List<Skill> skills = AiMoves.usableSkills(self, ctx);
        // One extra slot past the skills stands for the normal attack.
        int choice = random.nextInt(skills.size() + 1);
        if (choice == skills.size()) {
            return AiMoves.attack(self, pick(AiMoves.livingOpponents(self, ctx)));
        }
        return AiMoves.useSkill(self, skills.get(choice), ctx, this::pick);
    }

    private Unit pick(List<Unit> units) {
        return units.get(random.nextInt(units.size()));
    }
}
