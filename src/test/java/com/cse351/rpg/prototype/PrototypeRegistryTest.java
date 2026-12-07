package com.cse351.rpg.prototype;

import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.data.ItemContent;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import com.cse351.rpg.enemy.Enemy;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.status.BurnStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests that copies are independent while flyweights stay shared. */
class PrototypeRegistryTest {

    private final ItemCatalog items = ItemContent.createCatalog();
    private final UnitTypeRegistry types = new UnitTypeRegistry();
    private final SkillCatalog skills = new SkillCatalog();
    private final PrototypeRegistry prototypes = new PrototypeRegistry(types, skills, items);

    @Test
    void shouldShareFlyweightsWhenEnemiesAreCloned() {
        Enemy first = prototypes.newEnemy("enemy.goblin", 1);
        Enemy second = prototypes.newEnemy("enemy.goblin", 5);

        assertNotSame(first, second);
        assertSame(types.get("enemy.goblin"), first.getType());
        assertSame(first.getType(), second.getType());
        assertSame(skills.get("skill.slash"), first.getSkills().get(0));
        assertSame(first.getSkills().get(0), second.getSkills().get(0));
    }

    @Test
    void shouldKeepBattleDataSeparateWhenOneEnemyChanges() {
        Enemy hurt = prototypes.newEnemy("enemy.goblin", 1);
        hurt.takeDamage(10);
        hurt.gainAp(4);
        hurt.addStatus(new BurnStatus(1, 3));
        hurt.applyBuff(BuffType.POWERFUL, 2);

        Enemy fresh = prototypes.newEnemy("enemy.goblin", 1);

        assertEquals(fresh.getMaxHp(), fresh.getCurrentHp());
        assertEquals(Enemy.START_AP, fresh.getAp());
        assertFalse(fresh.hasStatus(StatusKind.BURN));
        assertTrue(fresh.getBuffs().isEmpty());
    }

    @Test
    void shouldNotChangeTemplateWhenCloneLevelIsRaised() {
        Enemy strong = prototypes.newEnemy("enemy.goblin", 9);
        Enemy weak = prototypes.newEnemy("enemy.goblin", 1);

        assertEquals(9, strong.getLevel());
        assertEquals(1, weak.getLevel());
        assertEquals(strong.getMaxHp(), strong.getCurrentHp());
        assertTrue(strong.getMaxHp() > weak.getMaxHp());
        assertEquals(9 * weak.getXpReward(), strong.getXpReward());
    }

    @Test
    void shouldKeepSkillTreeSeparateWhenOneHeroProgresses() {
        Hero trained = prototypes.newHero("hero.knight");
        trained.gainXp(100);
        assertTrue(trained.unlockSkill("skill.sunder"));
        trained.equipSkill(2, "skill.sunder");

        Hero fresh = prototypes.newHero("hero.knight");

        assertEquals(1, fresh.getLevel());
        assertEquals(0, fresh.getXp());
        assertEquals(0, fresh.getSkillPoints());
        assertFalse(fresh.getSkillTree().isUnlocked("skill.sunder"));
        assertEquals(2, fresh.getSkills().size());
        assertNotSame(trained.getSkillTree(), fresh.getSkillTree());
        assertSame(trained.getSkills().get(0), fresh.getSkills().get(0));
    }

    @Test
    void shouldRejectWhenIdIsWrongKindOrUnknown() {
        assertThrows(IllegalArgumentException.class, () -> prototypes.newHero("enemy.goblin"));
        assertThrows(IllegalArgumentException.class, () -> prototypes.newEnemy("hero.knight", 1));
        assertThrows(IllegalArgumentException.class, () -> prototypes.newHero("hero.nobody"));
    }
}
