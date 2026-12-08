package com.cse351.rpg.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.item.Equipment;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.item.Weapon;

/**
 * Console screen where the player changes a hero's weapon and the rings
 * and talismans in its two equipment slots.
 *
 * Only owned items are offered, and one copy of an item can be worn by
 * one hero at a time: an item is free if the player owns more copies of
 * it than are worn in the roster, not counting the slot being changed.
 * The stat changes are done by Hero, which rebuilds its Decorator chain.
 */
public class EquipmentScreen {
    // Option texts shared by the menus
    private static final String DONE = "Done";
    private static final String BACK = "Back";
    private static final String EMPTY_SLOT = "Empty this slot";
    private static final String EMPTY = "(empty)";
    private static final String NONE = "(none)";
    // Index of the weapon option in the main menu; slot n is at n + 1
    private static final int WEAPON_OPTION = 0;
    // Used in the free check when the weapon is the place being changed
    private static final int WEAPON_PLACE = -1;
    // Stats shown in the title, with their short names
    private static final List<StatType> SHOWN_STATS = List.of(StatType.STRENGTH,
            StatType.DEXTERITY, StatType.INTELLIGENCE, StatType.VITALITY, StatType.DEFENSE);
    private static final List<String> STAT_NAMES = List.of("STR", "DEX", "INT", "VIT", "DEF");

    // Shows the menus and reads the player's choices
    private final PlayerInput input;
    // Turns owned item ids into weapons and equipment
    private final ItemCatalog items;

    /**
     * Creates the equipment screen.
     *
     * @param input asks the player to pick from numbered menus
     * @param items used to look up the owned weapons and equipment
     */
    public EquipmentScreen(PlayerInput input, ItemCatalog items) {
        this.input = input;
        this.items = items;
    }

    /**
     * Opens the screen for a hero and stays open until the player picks Done.
     *
     * @param hero         the hero whose gear is changed
     * @param roster       every hero the player has, used to see which items are worn
     * @param ownedItemIds the ids of the items the player owns, one entry per copy
     */
    public void open(Hero hero, List<Hero> roster, List<String> ownedItemIds) {
        while (true) {
            List<String> options = new ArrayList<>();
            options.add("Weapon: " + (hero.getWeapon() == null ? NONE : hero.getWeapon().getName()));
            for (int slot = 0; slot < Hero.EQUIPMENT_SLOTS; slot++) {
                Equipment piece = hero.getEquipment(slot);
                options.add("Slot " + (slot + 1) + ": " + (piece == null ? EMPTY : piece.getName()));
            }
            options.add(DONE);
            int pick = input.chooseOption(title(hero), options);
            if (pick == WEAPON_OPTION) {
                weaponMenu(hero, roster, ownedItemIds);
            } else if (pick <= Hero.EQUIPMENT_SLOTS) {
                slotMenu(hero, pick - 1, roster, ownedItemIds);
            } else {
                return;
            }
        }
    }

    // Builds the menu title: the hero's name, level and current stats
    private String title(Hero hero) {
        StatSource stats = hero.getStats();
        StringBuilder title = new StringBuilder("Equipment: ").append(hero.getName())
                .append(" (level ").append(hero.getLevel()).append(") ");
        for (int i = 0; i < SHOWN_STATS.size(); i++) {
            title.append(i == 0 ? "" : ", ").append(STAT_NAMES.get(i)).append(' ')
                    .append(stats.get(SHOWN_STATS.get(i)));
        }
        return title.toString();
    }

    // Lists the free owned weapons except the current one and equips the chosen one
    private void weaponMenu(Hero hero, List<Hero> roster, List<String> ownedItemIds) {
        String currentId = hero.getWeapon() == null ? null : hero.getWeapon().getId();
        List<Weapon> choices = new ArrayList<>();
        List<String> options = new ArrayList<>();
        for (String id : new LinkedHashSet<>(ownedItemIds)) {
            Weapon weapon = items.weapon(id);
            if (weapon != null && !id.equals(currentId)
                    && isFree(id, hero, WEAPON_PLACE, roster, ownedItemIds)) {
                choices.add(weapon);
                options.add(weapon.getName());
            }
        }
        options.add(BACK);
        int pick = input.chooseOption("Choose a weapon for " + hero.getName(), options);
        if (pick < choices.size()) {
            hero.equipWeapon(choices.get(pick));
        }
    }

    // Lists the free owned rings and talismans for one slot and equips the chosen one
    private void slotMenu(Hero hero, int slot, List<Hero> roster, List<String> ownedItemIds) {
        Equipment current = hero.getEquipment(slot);
        List<Equipment> choices = new ArrayList<>();
        List<String> options = new ArrayList<>();
        for (String id : new LinkedHashSet<>(ownedItemIds)) {
            Equipment piece = items.equipment(id);
            if (piece != null && (current == null || !id.equals(current.getId()))
                    && isFree(id, hero, slot, roster, ownedItemIds)) {
                choices.add(piece);
                options.add(piece.getName());
            }
        }
        options.add(EMPTY_SLOT);
        options.add(BACK);
        int pick = input.chooseOption("Choose an item for slot " + (slot + 1), options);
        if (pick < choices.size()) {
            hero.equipItem(slot, choices.get(pick));
        } else if (pick == choices.size()) {
            hero.equipItem(slot, null);
        }
    }

    /*
     * Returns true if the player owns more copies of the item than are worn in
     * the roster, not counting the place being changed (the hero's weapon when
     * place is WEAPON_PLACE, otherwise that equipment slot).
     */
    private boolean isFree(String id, Hero hero, int place, List<Hero> roster, List<String> ownedItemIds) {
        List<Hero> wearers = new ArrayList<>(roster);
        if (!wearers.contains(hero)) {
            wearers.add(hero);
        }
        int worn = 0;
        for (Hero wearer : wearers) {
            boolean changing = wearer == hero;
            Weapon weapon = wearer.getWeapon();
            if (weapon != null && weapon.getId().equals(id) && !(changing && place == WEAPON_PLACE)) {
                worn++;
            }
            for (int slot = 0; slot < Hero.EQUIPMENT_SLOTS; slot++) {
                Equipment piece = wearer.getEquipment(slot);
                if (piece != null && piece.getId().equals(id) && !(changing && place == slot)) {
                    worn++;
                }
            }
        }
        return Collections.frequency(ownedItemIds, id) > worn;
    }
}
