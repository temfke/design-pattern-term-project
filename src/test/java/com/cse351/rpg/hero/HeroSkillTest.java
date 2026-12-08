package com.cse351.rpg.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    @Test
    void shouldEmptySlotWhenSkillIsUnequipped() {
        Hero hero = knightWithPoints(1);
        hero.unlockSkill("skill.slash");
        hero.equipSkill(0, "skill.slash");

        hero.unequipSkill(0);

        assertNull(hero.getSkillInSlot(0));
        assertTrue(hero.getSkills().isEmpty());
    }

    @Test
    void shouldReturnSkillByItsSlotWhenEarlierSlotIsEmpty() {
        Hero hero = knightWithPoints(1);
        hero.unlockSkill("skill.slash");

        hero.equipSkill(2, "skill.slash");

        assertNull(hero.getSkillInSlot(0));
        assertSame(slash, hero.getSkillInSlot(2));
        assertNull(hero.getSkillInSlot(SkillLoadout.SLOT_COUNT));
    }

    @Test
    void shouldEquipSkillInAnotherSlotWhenItsOldSlotIsEmptied() {
        Hero hero = knightWithPoints(1);
        hero.unlockSkill("skill.slash");
        hero.equipSkill(0, "skill.slash");

        hero.unequipSkill(0);

        assertTrue(hero.equipSkill(1, "skill.slash"));
        assertSame(slash, hero.getSkillInSlot(1));
    }
}
