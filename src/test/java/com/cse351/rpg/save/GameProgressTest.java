package com.cse351.rpg.save;

import com.cse351.rpg.data.ItemContent;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.prototype.PrototypeRegistry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests which gear the progress counts as owned and whether worn gear survives a save. */
class GameProgressTest {

    private final ItemCatalog items = ItemContent.createCatalog();
    private final PrototypeRegistry prototypes =
            new PrototypeRegistry(new UnitTypeRegistry(), new SkillCatalog(), items);

    @Test
    void shouldOwnStartingWeaponWhenHeroIsAdded() {
        GameProgress progress = new GameProgress();

        progress.addHero(prototypes.newHero("hero.knight"));

        assertEquals(List.of("weapon.iron_sword"), progress.getOwnedItemIds());
    }

    @Test
    void shouldOwnWornItemsWhenHeroIsAddedWithThem() {
        GameProgress progress = new GameProgress();
        Hero knight = prototypes.newHero("hero.knight");
        knight.equipItem(1, items.equipment("equip.iron_ring"));

        progress.addHero(knight);

        assertEquals(List.of("weapon.iron_sword", "equip.iron_ring"), progress.getOwnedItemIds());
    }

    @Test
    void shouldKeepEquippedRingWhenSaveIsRestored() {
        GameProgress progress = new GameProgress();
        progress.addHero(prototypes.newHero("hero.knight"));
        progress.addOwnedItem("equip.iron_ring");
        progress.getRoster().get(0).equipItem(1, items.equipment("equip.iron_ring"));

        GameProgress loaded = new GameProgress();
        loaded.restore(progress.createSave(), prototypes, items);

        assertEquals("equip.iron_ring", loaded.getRoster().get(0).getEquipment(1).getId());
        assertEquals(List.of("weapon.iron_sword", "equip.iron_ring"), loaded.getOwnedItemIds());
    }
}
