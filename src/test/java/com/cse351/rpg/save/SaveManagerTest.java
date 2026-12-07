package com.cse351.rpg.save;

import com.cse351.rpg.core.HeroSnapshot;
import com.cse351.rpg.data.ItemContent;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.prototype.PrototypeRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the memento round trip through a file. */
class SaveManagerTest {

    @TempDir
    private Path folder;

    private final ItemCatalog items = ItemContent.createCatalog();
    private final PrototypeRegistry prototypes =
            new PrototypeRegistry(new UnitTypeRegistry(), new SkillCatalog(), items);

    private GameProgress advancedProgress() {
        GameProgress progress = new GameProgress();
        Hero knight = prototypes.newHero("hero.knight");
        knight.gainXp(530);
        knight.unlockSkill("skill.sunder");
        knight.equipSkill(2, "skill.sunder");
        knight.equipWeapon(items.weapon("weapon.steel_sword"));
        knight.equipItem(1, items.equipment("equip.life_talisman"));
        progress.addHero(knight);
        progress.addHero(prototypes.newHero("hero.cleric"));
        progress.addOwnedItem("weapon.steel_sword");
        progress.getInventory().add("item.potion", 2);
        progress.advance();
        progress.advance();
        return progress;
    }

    @Test
    void shouldRestoreEverythingWhenSaveIsWrittenAndReadBack() {
        GameProgress original = advancedProgress();
        Path file = folder.resolve("saves").resolve("save.dat");
        new SaveManager(file).write(original.createSave());

        GameProgress loaded = new GameProgress();
        loaded.restore(new SaveManager(file).read(), prototypes, items);

        assertEquals(3, loaded.getCurrentLevel());
        assertEquals(snapshots(original), snapshots(loaded));
        assertEquals(List.of("weapon.steel_sword"), loaded.getOwnedItemIds());
        assertEquals(Map.of("item.potion", 2), loaded.getInventory().getCounts());
        Hero before = original.getRoster().get(0);
        Hero after = loaded.getRoster().get(0);
        assertEquals(before.getMaxHp(), after.getMaxHp());
        assertEquals(after.getMaxHp(), after.getCurrentHp());
        assertEquals(3, after.getSkills().size());
    }

    @Test
    void shouldKeepOldValuesWhenProgressChangesAfterSaving() {
        GameProgress progress = advancedProgress();
        GameSave save = progress.createSave();
        int xp = save.getRoster().get(0).xp();

        progress.getInventory().consume("item.potion");
        progress.getRoster().get(0).gainXp(50);
        progress.advance();
        progress.restore(save, prototypes, items);

        assertEquals(3, progress.getCurrentLevel());
        assertEquals(2, progress.getInventory().count("item.potion"));
        assertEquals(xp, progress.getRoster().get(0).getXp());
    }

    @Test
    void shouldReportNoSaveWhenFileIsMissing() {
        SaveManager saves = new SaveManager(folder.resolve("none.dat"));

        assertFalse(saves.hasSave());
        assertThrows(IllegalStateException.class, saves::read);
    }

    @Test
    void shouldReplaceOldSaveWhenWrittenAgain() {
        SaveManager saves = new SaveManager(folder.resolve("save.dat"));
        GameProgress progress = advancedProgress();
        saves.write(progress.createSave());
        progress.advance();
        saves.write(progress.createSave());

        assertTrue(saves.hasSave());
        assertEquals(4, saves.read().getLevelNumber());
    }

    @Test
    void shouldThrowWhenFileIsCorrupt() throws IOException {
        Path file = folder.resolve("save.dat");
        Files.writeString(file, "not a save");

        assertThrows(IllegalStateException.class, new SaveManager(file)::read);
    }

    private static List<HeroSnapshot> snapshots(GameProgress progress) {
        return progress.getRoster().stream().map(Hero::snapshot).toList();
    }
}
