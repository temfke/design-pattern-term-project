package com.cse351.rpg.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.StatType;

class HeroStatsTest {

    @Test
    void shouldDropBonusWhenItemIsUnequipped() {
        Hero hero = TestHeroes.knight();
        hero.equipItem(0, TestHeroes.IRON_RING);
        assertEquals(15, hero.getStats().get(StatType.DEFENSE));

        hero.equipItem(0, null);

        assertEquals(10, hero.getStats().get(StatType.DEFENSE));
    }

    @Test
    void shouldDropBuffWhenItExpires() {
        Hero hero = TestHeroes.knight();
        hero.applyBuff(BuffType.POWERFUL, 1);
        assertEquals(26, hero.getStats().get(StatType.STRENGTH));

        hero.tickBuffs();

        assertEquals(20, hero.getStats().get(StatType.STRENGTH));
    }
}
