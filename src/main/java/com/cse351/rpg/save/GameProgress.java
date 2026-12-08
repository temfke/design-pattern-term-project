package com.cse351.rpg.save;

import com.cse351.rpg.core.HeroSnapshot;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.prototype.PrototypeRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The player's live progress: the next level to play, the roster, the gear owned and the
 * consumables. It puts itself into a GameSave and restores itself from one.
 * Pattern: Memento, role: Originator.
 */
public class GameProgress {

    private static final int FIRST_LEVEL = 1;

    private int currentLevel = FIRST_LEVEL;
    private final List<Hero> roster = new ArrayList<>();
    private final List<String> ownedItemIds = new ArrayList<>();
    private Inventory inventory = new Inventory();

    /** Captures the current progress. Later changes do not reach the returned save. */
    public GameSave createSave() {
        List<HeroSnapshot> snapshots = roster.stream().map(Hero::snapshot).toList();
        return new GameSave(currentLevel, snapshots, ownedItemIds, inventory.getCounts());
    }

    /**
     * Replaces the current progress with the saved one. Heroes are rebuilt from their templates,
     * so they come back with full HP and no statuses or buffs.
     */
    public void restore(GameSave save, PrototypeRegistry prototypes, ItemCatalog items) {
        // Build everything first, so a bad save leaves the current progress as it was.
        List<Hero> heroes = save.getRoster().stream().map(s -> rebuild(s, prototypes)).toList();
        Inventory restored = new Inventory();
        save.getInventory().forEach(restored::add);

        currentLevel = save.getLevelNumber();
        roster.clear();
        roster.addAll(heroes);
        ownedItemIds.clear();
        save.getOwnedItemIds().stream()
                .filter(id -> items.weapon(id) != null || items.equipment(id) != null)
                .forEach(ownedItemIds::add);
        inventory = restored;
    }

    /** Moves on to the next level. */
    public void advance() {
        currentLevel++;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public List<Hero> getRoster() {
        return Collections.unmodifiableList(roster);
    }

    /** Adds a hero to the roster. The gear the hero arrives with becomes owned too. */
    public void addHero(Hero hero) {
        roster.add(hero);
        recordGear(hero);
    }

    /** Returns true if a hero of this template is already in the roster. */
    public boolean hasHero(String templateId) {
        return roster.stream().anyMatch(hero -> hero.getType().getId().equals(templateId));
    }

    public List<String> getOwnedItemIds() {
        return Collections.unmodifiableList(ownedItemIds);
    }

    /** Records a weapon, ring or talisman as owned. */
    public void addOwnedItem(String itemId) {
        ownedItemIds.add(itemId);
    }

    public boolean ownsItem(String itemId) {
        return ownedItemIds.contains(itemId);
    }

    public Inventory getInventory() {
        return inventory;
    }

    // Each piece is a new copy, so it can be swapped out and equipped again later.
    private void recordGear(Hero hero) {
        if (hero.getWeapon() != null) {
            addOwnedItem(hero.getWeapon().getId());
        }
        for (int slot = 0; slot < Hero.EQUIPMENT_SLOTS; slot++) {
            if (hero.getEquipment(slot) != null) {
                addOwnedItem(hero.getEquipment(slot).getId());
            }
        }
    }

    private static Hero rebuild(HeroSnapshot snapshot, PrototypeRegistry prototypes) {
        Hero hero = prototypes.newHero(snapshot.templateId());
        hero.restore(snapshot);
        return hero;
    }
}
