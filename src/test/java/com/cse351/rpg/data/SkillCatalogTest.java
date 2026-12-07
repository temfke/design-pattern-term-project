package com.cse351.rpg.data;

import com.cse351.rpg.core.Skill;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the skill flyweight factory and its prerequisite chains. */
class SkillCatalogTest {

    private final SkillCatalog skills = new SkillCatalog();

    @Test
    void shouldReturnSameSkillWhenIdIsLookedUpAgain() {
        assertSame(skills.get("skill.slash"), skills.get("skill.slash"));
        assertSame(skills.get("skill.slash"), skills.getAll(List.of("skill.slash")).get(0));
    }

    @Test
    void shouldKeepPrerequisitesInsideTheHeroTreeWhenHeroNeedsThem() {
        UnitTypeRegistry types = new UnitTypeRegistry();
        for (String heroId : types.getIds().stream().filter(id -> id.startsWith("hero.")).toList()) {
            List<String> tree = types.get(heroId).getSkillIds();
            for (Skill skill : skills.getAll(tree)) {
                assertTrue(tree.containsAll(skill.getRequires()), heroId + " cannot unlock " + skill.getId());
            }
        }
    }

    @Test
    void shouldRejectWhenSkillIsUnknown() {
        assertThrows(IllegalArgumentException.class, () -> skills.get("skill.nothing"));
    }
}
