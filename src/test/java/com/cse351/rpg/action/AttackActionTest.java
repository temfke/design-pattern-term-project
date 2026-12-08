package com.cse351.rpg.action;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.Unit;

class AttackActionTest {
    private final FakeUnit knight = new FakeUnit("Knight");
    private final FakeUnit goblin = new FakeUnit("Goblin");
    private final RecordingBattleContext ctx = new RecordingBattleContext();

    @Test
    void shouldDealPhysicalDamageWhenExecuted() {
        new AttackAction(knight, goblin).execute(ctx);

        assertEquals(1, ctx.hits.size());
        assertEquals(new RecordingBattleContext.Hit(knight, goblin, DamageType.PHYSICAL, 20), ctx.hits.get(0));
    }

    @Test
    void shouldGainOneApWhenExecuted() {
        new AttackAction(knight, goblin).execute(ctx);

        assertEquals(Unit.START_AP + 1, knight.getAp());
    }
}
