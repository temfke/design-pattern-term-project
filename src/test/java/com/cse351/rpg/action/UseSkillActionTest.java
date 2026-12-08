package com.cse351.rpg.action;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.core.Unit;

class UseSkillActionTest {
    private final FakeUnit knight = new FakeUnit("Knight");
    private final FakeUnit goblin = new FakeUnit("Goblin");
    private final RecordingBattleContext ctx = new RecordingBattleContext();
    private final List<Unit> hitTargets = new ArrayList<>();

    private Skill skillCosting(int apCost) {
        return new Skill("skill.test", "Test", "", apCost, TargetType.SINGLE_ENEMY,
                List.of((user, target, c) -> hitTargets.add(target)), 1, List.of());
    }

    @Test
    void shouldSpendApBeforeUsingSkillWhenAffordable() {
        new UseSkillAction(knight, skillCosting(2), List.of(goblin)).execute(ctx);

        assertEquals(Unit.START_AP - 2, knight.getAp());
        assertEquals(List.of(goblin), hitTargets);
    }

    @Test
    void shouldDoNothingWhenApIsTooLow() {
        new UseSkillAction(knight, skillCosting(Unit.START_AP + 1), List.of(goblin)).execute(ctx);

        assertEquals(Unit.START_AP, knight.getAp());
        assertEquals(List.of(), hitTargets);
    }
}
