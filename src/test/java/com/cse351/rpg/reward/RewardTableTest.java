package com.cse351.rpg.reward;

import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.data.ItemContent;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.level.LevelDefinition;
import com.cse351.rpg.prototype.PrototypeRegistry;
import com.cse351.rpg.save.GameProgress;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests item drops and hero recruiting. */
class RewardTableTest {

    private final ItemCatalog items = ItemContent.createCatalog();
    private final List<GameEvent> events = new ArrayList<>();
    private final EventBus eventBus = new EventBus();
    private final GameProgress progress = new GameProgress();
    private final RewardTable rewards = new RewardTable(new Random(1), items, eventBus,
            new PrototypeRegistry(new UnitTypeRegistry(), new SkillCatalog(), items));

    RewardTableTest() {
        eventBus.subscribe(events::add);
    }

    private static LevelDefinition levelWith(int enemyLevel, String... pool) {
        return new LevelDefinition(1, false, List.of("enemy.goblin"), enemyLevel, List.of(pool));
    }

    @Test
    void shouldFillInventoryWhenConsumableDrops() {
        rewards.grant(levelWith(1, "item.potion"), progress);

        assertEquals(1, progress.getInventory().count("item.potion"));
        assertEquals(EventType.ITEM_DROPPED, events.get(0).type());
    }

    @Test
    void shouldNotGiveGearTwiceWhenAlreadyOwned() {
        rewards.grant(levelWith(1, "weapon.steel_sword"), progress);
        rewards.grant(levelWith(1, "weapon.steel_sword"), progress);

        assertEquals(List.of("weapon.steel_sword"), progress.getOwnedItemIds());
        assertEquals(1, events.size());
    }

    @Test
    void shouldRecruitTrainedHeroWhenPoolHoldsHeroId() {
        rewards.grant(levelWith(4, "hero.ranger"), progress);
        rewards.grant(levelWith(4, "hero.ranger"), progress);

        assertEquals(1, progress.getRoster().size());
        Hero ranger = progress.getRoster().get(0);
        assertEquals(4, ranger.getLevel());
        assertEquals(3, ranger.getSkillPoints());
        assertTrue(progress.hasHero("hero.ranger"));
    }
}
