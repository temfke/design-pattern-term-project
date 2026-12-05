package com.cse351.rpg.combat;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.Unit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimpleBattleContextTest {

    private final Unit knight = FakeUnit.hero("Knight", 10, 5, 10, 0);
    private final Unit mage = FakeUnit.hero("Mage", 10, 5, 10, 0);
    private final Unit goblin = FakeUnit.enemy("Goblin", 10, 5, 10, 0);
    private final EventBus eventBus = new EventBus();
    private final List<GameEvent> events = new ArrayList<>();
    private final Inventory inventory = new Inventory();
    private final SimpleBattleContext ctx =
            new SimpleBattleContext(List.of(knight, mage), List.of(goblin), inventory, eventBus);

    SimpleBattleContextTest() {
        eventBus.subscribe(events::add);
    }

    @Test
    void shouldReturnOwnSideWhenAskedForAllies() {
        assertEquals(List.of(knight, mage), ctx.alliesOf(mage));
        assertEquals(List.of(goblin), ctx.alliesOf(goblin));
    }

    @Test
    void shouldReturnOtherSideWhenAskedForOpponents() {
        assertEquals(List.of(goblin), ctx.opponentsOf(knight));
        assertEquals(List.of(knight, mage), ctx.opponentsOf(goblin));
    }

    @Test
    void shouldReturnEmptyListWhenUnitIsNotInBattle() {
        Unit stranger = FakeUnit.enemy("Stranger", 1, 1, 1, 0);

        assertTrue(ctx.alliesOf(stranger).isEmpty());
        assertTrue(ctx.opponentsOf(stranger).isEmpty());
    }

    @Test
    void shouldShareInventoryAndEventBus() {
        assertSame(inventory, ctx.getInventory());
        assertSame(eventBus, ctx.getEventBus());
    }

    @Test
    void shouldTakeHpAndPublishEventWhenDealingDamage() {
        int dealt = ctx.dealDamage(knight, goblin, DamageType.PHYSICAL, 30);

        assertEquals(30, dealt);
        assertEquals(70, goblin.getCurrentHp());
        assertEquals(EventType.DAMAGE_DEALT, events.get(0).type());
        assertSame(goblin, events.get(0).source());
        assertEquals(30, events.get(0).amount());
    }

    @Test
    void shouldNotDealMoreThanRemainingHpWhenHitIsLethal() {
        assertEquals(100, ctx.dealDamage(knight, goblin, DamageType.PHYSICAL, 500));
        assertEquals(0, goblin.getCurrentHp());
    }

    @Test
    void shouldDealNothingWhenTargetIsKnockedOut() {
        ctx.dealDamage(knight, goblin, DamageType.PHYSICAL, 500);

        assertEquals(0, ctx.dealDamage(knight, goblin, DamageType.PHYSICAL, 30));
    }
}
