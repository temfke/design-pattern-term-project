package com.cse351.rpg.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HeroXpTest {

    @Test
    void shouldLevelUpAndAddPointWhenXpReachesNext() {
        Hero hero = TestHeroes.knight();

        int levels = hero.gainXp(100);

        assertEquals(1, levels);
        assertEquals(2, hero.getLevel());
        assertEquals(1, hero.getSkillPoints());
        assertEquals(0, hero.getXp());
    }

    @Test
    void shouldKeepLeftoverXpWhenLevellingUp() {
        Hero hero = TestHeroes.knight();

        hero.gainXp(150);

        assertEquals(2, hero.getLevel());
        assertEquals(50, hero.getXp());
    }

    @Test
    void shouldGainSeveralLevelsWhenXpIsLarge() {
        Hero hero = TestHeroes.knight();

        // 100 (level 1 to 2) + 400 (level 2 to 3)
        int levels = hero.gainXp(500);

        assertEquals(2, levels);
        assertEquals(3, hero.getLevel());
        assertEquals(2, hero.getSkillPoints());
    }

    @Test
    void shouldIgnoreXpWhenAmountIsNotPositive() {
        Hero hero = TestHeroes.knight();

        assertEquals(0, hero.gainXp(0));
        assertEquals(0, hero.gainXp(-5));

        assertEquals(0, hero.getXp());
    }
}
