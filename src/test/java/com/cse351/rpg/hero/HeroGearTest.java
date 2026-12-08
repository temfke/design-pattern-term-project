package com.cse351.rpg.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HeroGearTest {

    @Test
    void shouldReturnEquippedGearWhenGettersAreCalled() {
        Hero hero = TestHeroes.knight();
        hero.equipItem(1, TestHeroes.IRON_RING);

        assertEquals(TestHeroes.IRON_RING, hero.getEquipment(1));
        assertEquals(null, hero.getEquipment(0));
        assertEquals(null, hero.getEquipment(Hero.EQUIPMENT_SLOTS));
        assertEquals(null, hero.getWeapon());
    }
}
