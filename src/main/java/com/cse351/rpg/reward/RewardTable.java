package com.cse351.rpg.reward;

import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Item;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.hero.LevelCurve;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.level.LevelDefinition;
import com.cse351.rpg.prototype.PrototypeRegistry;
import com.cse351.rpg.save.GameProgress;

import java.util.List;
import java.util.Random;

/**
 * Hands out the rewards of a cleared level: every new hero in its reward pool joins the roster,
 * and one item of the pool drops. Each reward is announced with ITEM_DROPPED.
 */
public class RewardTable {

    private static final String HERO_PREFIX = "hero.";

    private final Random random;
    private final ItemCatalog items;
    private final EventBus eventBus;
    private final PrototypeRegistry prototypes;

    public RewardTable(Random random, ItemCatalog items, EventBus eventBus, PrototypeRegistry prototypes) {
        this.random = random;
        this.items = items;
        this.eventBus = eventBus;
        this.prototypes = prototypes;
    }

    /** Gives the level's rewards to the player. Heroes and gear already owned are not given twice. */
    public void grant(LevelDefinition level, GameProgress progress) {
        level.rewardPool().stream()
                .filter(id -> id.startsWith(HERO_PREFIX) && !progress.hasHero(id))
                .forEach(id -> recruit(id, level.enemyLevel(), progress));
        List<String> drops = level.rewardPool().stream()
                .filter(id -> !id.startsWith(HERO_PREFIX) && !progress.ownsItem(id))
                .toList();
        if (!drops.isEmpty()) {
            drop(drops.get(random.nextInt(drops.size())), progress);
        }
    }

    // A recruit is trained up to the level of the enemies just beaten, with the skill points to match.
    private void recruit(String heroId, int level, GameProgress progress) {
        Hero hero = prototypes.newHero(heroId);
        while (hero.getLevel() < level) {
            hero.gainXp(LevelCurve.xpToNext(hero.getLevel()) - hero.getXp());
        }
        progress.addHero(hero);
        announce(hero.getName() + " joins your roster!");
    }

    private void drop(String id, GameProgress progress) {
        Item consumable = items.consumable(id);
        if (consumable != null) {
            progress.getInventory().add(id, 1);
            announce("You found: " + consumable.getName());
            return;
        }
        progress.addOwnedItem(id);
        announce("You found: " + gearName(id));
    }

    private String gearName(String id) {
        if (items.weapon(id) != null) {
            return items.weapon(id).getName();
        }
        if (items.equipment(id) != null) {
            return items.equipment(id).getName();
        }
        throw new IllegalStateException("Unknown reward id: " + id);
    }

    private void announce(String message) {
        eventBus.publish(new GameEvent(EventType.ITEM_DROPPED, message, null, 1));
    }
}
