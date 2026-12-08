package com.cse351.rpg.action;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.Item;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.core.Unit;

class UseItemActionTest {
    private final FakeUnit knight = new FakeUnit("Knight");
    private final RecordingBattleContext ctx = new RecordingBattleContext();
    private final List<Unit> usedOn = new ArrayList<>();
    private final Item potion = new Item("item.potion", "Potion", "", TargetType.SINGLE_ALLY,
            (user, target, c) -> usedOn.add(target));

    @Test
    void shouldConsumeItemWhenUsed() {
        ctx.getInventory().add("item.potion", 1);

        new UseItemAction(knight, potion, knight).execute(ctx);

        assertEquals(0, ctx.getInventory().count("item.potion"));
        assertEquals(List.of(knight), usedOn);
    }

    @Test
    void shouldDoNothingWhenItemIsNotInInventory() {
        new UseItemAction(knight, potion, knight).execute(ctx);

        assertEquals(List.of(), usedOn);
    }
}
