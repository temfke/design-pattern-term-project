package com.cse351.rpg.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.HeroSnapshot;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatType;

class HeroSnapshotTest {
    private final Skill slash = TestHeroes.skill("skill.slash", 1);

    @Test
    void shouldRestoreSameProgressWhenSnapshotIsRestored() {
        Hero hero = TestHeroes.knight(slash);
        hero.gainXp(150);
        hero.unlockSkill("skill.slash");
        hero.equipSkill(0, "skill.slash");
        hero.equipItem(1, TestHeroes.IRON_RING);
        HeroSnapshot snap = hero.snapshot();

        Hero restored = TestHeroes.knight(slash);
        restored.restore(snap);

        assertEquals(2, restored.getLevel());
        assertEquals(50, restored.getXp());
        assertEquals(0, restored.getSkillPoints());
        assertTrue(restored.getSkillTree().isUnlocked("skill.slash"));
        assertEquals("skill.slash", restored.getSkills().get(0).getId());
        // Defense 10 + Iron Ring 5, so the ring was restored
        assertEquals(15, restored.getStats().get(StatType.DEFENSE));
    }

    @Test
    void shouldKeepOwnSkillTreeWhenCopied() {
        Hero hero = TestHeroes.knight(slash);
        hero.gainXp(100);
        Hero copy = hero.copy();

        copy.unlockSkill("skill.slash");

        assertTrue(copy.getSkillTree().isUnlocked("skill.slash"));
        assertFalse(hero.getSkillTree().isUnlocked("skill.slash"));
        assertEquals(1, hero.getSkillPoints());
    }

    @Test
    void shouldKeepEmptySlotWhenSnapshotIsRestored() {
        Hero hero = TestHeroes.knight(slash);
        hero.gainXp(LevelCurve.xpToNext(hero.getLevel()));
        hero.unlockSkill("skill.slash");
        hero.equipSkill(2, "skill.slash");

        Hero restored = TestHeroes.knight(slash);
        restored.restore(hero.snapshot());

        assertNull(restored.getSkillInSlot(0));
        assertNull(restored.getSkillInSlot(1));
        assertSame(slash, restored.getSkillInSlot(2));
    }

    @Test
    void shouldFillFirstSlotsWhenSaveListsFewerSlots() {
        // A save written before empty slots were kept lists only the equipped skills
        HeroSnapshot oldSave = new HeroSnapshot("hero.knight", 1, 0, 0, null, List.of(),
                List.of("skill.slash"), List.of("skill.slash"));

        Hero restored = TestHeroes.knight(slash);
        restored.restore(oldSave);

        assertSame(slash, restored.getSkillInSlot(0));
        assertNull(restored.getSkillInSlot(1));
    }

    @Test
    void shouldKeepEmptySlotWhenCopied() {
        Hero hero = TestHeroes.knight(slash);
        hero.gainXp(LevelCurve.xpToNext(hero.getLevel()));
        hero.unlockSkill("skill.slash");
        hero.equipSkill(1, "skill.slash");

        Hero copy = hero.copy();

        assertNull(copy.getSkillInSlot(0));
        assertSame(slash, copy.getSkillInSlot(1));
    }
}
