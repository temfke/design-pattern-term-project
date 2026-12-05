package com.cse351.rpg.effect;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.state.FrozenState;
import com.cse351.rpg.state.NormalState;
import com.cse351.rpg.status.BurnStatus;
import com.cse351.rpg.status.MarkStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApConditionTest {

    private final FakeUnit target = FakeUnit.named("Goblin");

    ApConditionTest() {
        target.setState(new NormalState());
    }

    @Test
    void shouldAlwaysBeMetWhenConditionIsAlways() {
        assertTrue(ApCondition.ALWAYS.isMet(target));
    }

    @Test
    void shouldNotMeetTargetConditionsWhenTargetIsPlain() {
        assertFalse(ApCondition.TARGET_MARKED.isMet(target));
        assertFalse(ApCondition.TARGET_BURNING.isMet(target));
        assertFalse(ApCondition.TARGET_FROZEN.isMet(target));
        assertFalse(ApCondition.TARGET_KNOCKED_OUT.isMet(target));
    }

    @Test
    void shouldBeMetWhenTargetIsMarked() {
        target.addStatus(new MarkStatus(0.25));

        assertTrue(ApCondition.TARGET_MARKED.isMet(target));
    }

    @Test
    void shouldNotBeMetWhenMarkHasPopped() {
        MarkStatus mark = new MarkStatus(0.25);
        target.addStatus(mark);

        mark.modifyIncomingDamage(10, DamageType.PHYSICAL);

        assertFalse(ApCondition.TARGET_MARKED.isMet(target));
    }

    @Test
    void shouldBeMetWhenTargetIsBurning() {
        target.addStatus(new BurnStatus(1, 3));

        assertTrue(ApCondition.TARGET_BURNING.isMet(target));
    }

    @Test
    void shouldBeMetWhenTargetIsFrozen() {
        target.setState(new FrozenState(2));

        assertTrue(ApCondition.TARGET_FROZEN.isMet(target));
    }

    @Test
    void shouldNotCountAsFrozenWhenStateIsNotSetYet() {
        target.setState(null);

        assertFalse(ApCondition.TARGET_FROZEN.isMet(target));
    }

    @Test
    void shouldBeMetWhenTargetIsKnockedOut() {
        target.knockOut();

        assertTrue(ApCondition.TARGET_KNOCKED_OUT.isMet(target));
    }

    @Test
    void shouldBeMetWhenTargetIsAtZeroHpBeforeBattleKnocksItOut() {
        target.takeDamage(target.getMaxHp());

        assertTrue(ApCondition.TARGET_KNOCKED_OUT.isMet(target));
    }
}
