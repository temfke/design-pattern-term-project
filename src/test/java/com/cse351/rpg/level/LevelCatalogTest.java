package com.cse351.rpg.level;

import com.cse351.rpg.data.ItemContent;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.prototype.PrototypeRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests that every level is complete and refers only to content that exists. */
class LevelCatalogTest {

    private final LevelCatalog levels = new LevelCatalog();

    @Test
    void shouldHaveBossesWhenLevelIsMultipleOfFour() {
        assertEquals(LevelCatalog.LEVEL_COUNT, levels.count());
        for (int n = 1; n <= levels.count(); n++) {
            LevelDefinition level = levels.get(n);
            assertEquals(n, level.number());
            assertEquals(n % 4 == 0, level.boss());
            assertEquals(level.boss(), level.enemyIds().contains("boss.level" + n));
        }
    }

    @Test
    void shouldOnlyUseKnownIdsWhenLevelsAreRead() {
        ItemCatalog items = ItemContent.createCatalog();
        PrototypeRegistry prototypes = new PrototypeRegistry(new UnitTypeRegistry(), new SkillCatalog(), items);
        for (int n = 1; n <= levels.count(); n++) {
            LevelDefinition level = levels.get(n);
            level.enemyIds().forEach(id -> prototypes.newEnemy(id, level.enemyLevel()));
            for (String id : level.rewardPool()) {
                if (id.startsWith("hero.")) {
                    prototypes.newHero(id);
                } else {
                    assertTrue(items.weapon(id) != null || items.equipment(id) != null
                            || items.consumable(id) != null, "Unknown reward " + id);
                }
            }
        }
    }

    @Test
    void shouldRejectWhenLevelNumberIsOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> levels.get(0));
        assertThrows(IllegalArgumentException.class, () -> levels.get(LevelCatalog.LEVEL_COUNT + 1));
    }
}
