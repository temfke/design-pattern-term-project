package com.cse351.rpg.combat;

import com.cse351.rpg.core.Unit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DexterityTurnOrderTest {

    private final DexterityTurnOrder turnOrder = new DexterityTurnOrder();

    @Test
    void shouldPutHighestDexterityFirst() {
        Unit slow = FakeUnit.hero("Slow", 5, 3, 10, 0);
        Unit fast = FakeUnit.enemy("Fast", 5, 9, 10, 0);
        Unit middle = FakeUnit.hero("Middle", 5, 6, 10, 0);

        assertEquals(List.of(fast, middle, slow), turnOrder.order(List.of(slow, fast, middle)));
    }

    @Test
    void shouldPutHeroFirstWhenDexterityIsTied() {
        Unit enemy = FakeUnit.enemy("Aardvark", 5, 7, 10, 0);
        Unit hero = FakeUnit.hero("Zed", 5, 7, 10, 0);

        assertEquals(List.of(hero, enemy), turnOrder.order(List.of(enemy, hero)));
    }

    @Test
    void shouldSortAlphabeticallyWhenDexterityAndSideAreTied() {
        Unit bob = FakeUnit.hero("Bob", 5, 7, 10, 0);
        Unit alice = FakeUnit.hero("Alice", 5, 7, 10, 0);

        assertEquals(List.of(alice, bob), turnOrder.order(List.of(bob, alice)));
    }

    @Test
    void shouldNotChangeGivenListWhenOrdering() {
        Unit slow = FakeUnit.hero("Slow", 5, 1, 10, 0);
        Unit fast = FakeUnit.hero("Fast", 5, 9, 10, 0);
        List<Unit> units = new ArrayList<>(List.of(slow, fast));

        turnOrder.order(units);

        assertEquals(List.of(slow, fast), units);
    }
}
