package com.cse351.rpg.combat;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.status.MarkStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Checks that a real Mark boosts only the next hit that goes through the battle context. */
class MarkedTargetTest {

    @Test
    void shouldBoostOnlyNextHitWhenTargetIsMarked() {
        Unit knight = FakeUnit.hero("Knight", 10, 5, 10, 0);
        Unit goblin = FakeUnit.enemy("Goblin", 10, 5, 10, 0);
        SimpleBattleContext ctx = new SimpleBattleContext(List.of(knight), List.of(goblin), new Inventory(), new EventBus());
        goblin.addStatus(new MarkStatus(0.5));

        assertEquals(30, ctx.dealDamage(knight, goblin, DamageType.PHYSICAL, 20));
        assertFalse(goblin.hasStatus(StatusKind.MARK));
        assertEquals(20, ctx.dealDamage(knight, goblin, DamageType.PHYSICAL, 20));
    }
}
