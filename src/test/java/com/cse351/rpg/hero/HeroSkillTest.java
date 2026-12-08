package com.cse351.rpg.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.Skill;

class HeroSkillTest {
    private final Skill slash = TestHeroes.skill("skill.slash", 1);
    private final Skill cleave = TestHeroes.skill("skill.cleave", 1, "skill.slash");
    private final Skill bash = TestHeroes.skill("skill.bash", 2);

    // Gives the hero the points of reaching the given level
    private Hero knightWithPoints(int points) {
        Hero hero = TestHeroes.knight(slash, cleave, bash);
        for (int i = 0; i < points; i++) {
            hero.gainXp(LevelCurve.xpToNext(hero.getLevel()));
        }
        return hero;
    }

    @Test
    void shouldSpendPointsWhenSkillIsUnlocked() {
        Hero hero = knightWithPoints(2);

        assertTrue(hero.unlockSkill("skill.bash"));

        assertEquals(0, hero.getSkillPoints());
        assertTrue(hero.getSkillTree().isUnlocked("skill.bash"));
    }

    @Test
    void shouldNotUnlockWhenPointsAreTooFew() {
        Hero hero = knightWithPoints(1);

        assertFalse(hero.unlockSkill("skill.bash"));

        assertEquals(1, hero.getSkillPoints());
    }

    @Test
    void shouldNotUnlockWhenRequiredSkillIsLocked() {
        Hero hero = knightWithPoints(2);

        assertFalse(hero.unlockSkill("skill.cleave"));

        assertEquals(2, hero.getSkillPoints());
    }

    @Test
    void shouldNotEquipWhenSkillIsLocked() {
        Hero hero = knightWithPoints(0);

        assertFalse(hero.equipSkill(0, "skill.slash"));

        assertTrue(hero.getSkills().isEmpty());
    }

    @Test
    void shouldNotEquipWhenSkillIsInAnotherSlot() {
        Hero hero = knightWithPoints(1);
        hero.unlockSkill("skill.slash");
        assertTrue(hero.equipSkill(0, "skill.slash"));

        assertFalse(hero.equipSkill(1, "skill.slash"));

        assertEquals(1, hero.getSkills().size());
    }
}
