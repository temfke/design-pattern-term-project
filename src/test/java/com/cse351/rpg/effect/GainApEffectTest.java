package com.cse351.rpg.effect;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.Effect;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.status.MarkStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GainApEffectTest {

    private final FakeUnit rogue = FakeUnit.named("Rogue");
    private final FakeUnit goblin = FakeUnit.named("Goblin");
    private final RecordingBattleContext ctx = new RecordingBattleContext(List.of(rogue), List.of(goblin));

    @Test
    void shouldGiveApToUserWhenConditionIsAlways() {
        new GainApEffect(2, ApCondition.ALWAYS).apply(rogue, goblin, ctx);

        assertEquals(Unit.START_AP + 2, rogue.getAp());
        assertEquals(Unit.START_AP, goblin.getAp());
    }

    @Test
    void shouldPublishApGainedWhenConditionIsMet() {
        new GainApEffect(2, ApCondition.ALWAYS).apply(rogue, goblin, ctx);

        GameEvent event = ctx.singleEvent(EventType.AP_CHANGED);
        assertSame(rogue, event.source());
        assertEquals(2, event.amount());
    }

    @Test
    void shouldGiveApWhenTargetIsMarked() {
        goblin.addStatus(new MarkStatus(0.25));

        new GainApEffect(2, ApCondition.TARGET_MARKED).apply(rogue, goblin, ctx);

        assertEquals(Unit.START_AP + 2, rogue.getAp());
    }

    @Test
    void shouldNotGiveApWhenConditionIsNotMet() {
        new GainApEffect(2, ApCondition.TARGET_MARKED).apply(rogue, goblin, ctx);

        assertEquals(Unit.START_AP, rogue.getAp());
        assertTrue(ctx.eventsOf(EventType.AP_CHANGED).isEmpty());
    }

    @Test
    void shouldStopAtMaxApWhenNearCap() {
        rogue.gainAp(Unit.MAX_AP - Unit.START_AP - 1);

        new GainApEffect(2, ApCondition.ALWAYS).apply(rogue, goblin, ctx);

        assertEquals(Unit.MAX_AP, rogue.getAp());
        assertEquals(1, ctx.singleEvent(EventType.AP_CHANGED).amount());
    }

    @Test
    void shouldPublishNothingWhenAlreadyAtMaxAp() {
        rogue.gainAp(Unit.MAX_AP);

        new GainApEffect(2, ApCondition.ALWAYS).apply(rogue, goblin, ctx);

        assertEquals(Unit.MAX_AP, rogue.getAp());
        assertTrue(ctx.eventsOf(EventType.AP_CHANGED).isEmpty());
    }

    @Test
    void shouldNotGiveApWhenUserIsKnockedOut() {
        rogue.knockOut();

        new GainApEffect(2, ApCondition.ALWAYS).apply(rogue, goblin, ctx);

        assertEquals(Unit.START_AP, rogue.getAp());
    }

    @Test
    void shouldGiveApWhenPlacedBeforeDamageOnMarkedTarget() {
        goblin.addStatus(new MarkStatus(0.25));

        opportunist(new GainApEffect(2, ApCondition.TARGET_MARKED), new DamageEffect(DamageType.PHYSICAL, 1.0))
                .use(rogue, List.of(goblin), ctx);

        assertEquals(Unit.START_AP + 2, rogue.getAp());
    }

    @Test
    void shouldMissMarkWhenPlacedAfterDamageBecauseHitPopsIt() {
        goblin.addStatus(new MarkStatus(0.25));

        opportunist(new DamageEffect(DamageType.PHYSICAL, 1.0), new GainApEffect(2, ApCondition.TARGET_MARKED))
                .use(rogue, List.of(goblin), ctx);

        assertEquals(Unit.START_AP, rogue.getAp());
    }

    @Test
    void shouldGiveApWhenDamageBeforeItKnocksOutTarget() {
        goblin.takeDamage(goblin.getMaxHp() - 1);

        opportunist(new DamageEffect(DamageType.PHYSICAL, 1.0), new GainApEffect(2, ApCondition.TARGET_KNOCKED_OUT))
                .use(rogue, List.of(goblin), ctx);

        assertEquals(Unit.START_AP + 2, rogue.getAp());
    }

    @Test
    void shouldRejectMissingConditionWhenCreated() {
        assertThrows(NullPointerException.class, () -> new GainApEffect(2, null));
    }

    /** Builds a skill that runs the given effects in order, like the Opportunist skill in the design. */
    private static Skill opportunist(Effect... effects) {
        return new Skill("skill.test_opportunist", "Opportunist", "Test skill", 0, TargetType.SINGLE_ENEMY,
                List.of(effects), 0, List.of());
    }
}
