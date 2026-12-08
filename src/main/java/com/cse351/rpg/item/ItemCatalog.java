package com.cse351.rpg.item;

import java.util.HashMap;
import java.util.Map;

import com.cse351.rpg.core.Item;

/**
 * Catalog of all items in the game, looked up by id.
 *
 * It holds the weapons, equipment and consumables, so other classes
 * (Hero, UseItemAction, the save system) can get an item from its id
 * instead of creating it themselves.
 */
public class ItemCatalog {
    // All weapons, keyed by id
    private final Map<String, Weapon> weapons;
    // All equipment pieces, keyed by id
    private final Map<String, Equipment> equipments;
    // All consumable items (potions and similar), keyed by id
    private final Map<String, Item> consumables;

    /**
     * Creates a catalog from the given item maps.
     * Each map is copied, so later changes to the caller's maps
     * do not affect this object.
     *
     * @param weapons     weapons keyed by id
     * @param equipments  equipment keyed by id
     * @param consumables consumable items keyed by id
     */
    public ItemCatalog(Map<String, Weapon> weapons, Map<String, Equipment> equipments,
                       Map<String, Item> consumables) {
        this.weapons = new HashMap<>(weapons);
        this.equipments = new HashMap<>(equipments);
        this.consumables = new HashMap<>(consumables);
    }

    /**
     * Looks up a weapon by id.
     *
     * @param id the weapon's id
     * @return the weapon, or null if no weapon has that id
     */
    public Weapon weapon(String id) {
        return weapons.get(id);
    }

    /**
     * Looks up an equipment piece by id.
     *
     * @param id the equipment's id
     * @return the equipment, or null if none has that id
     */
    public Equipment equipment(String id) {
        return equipments.get(id);
    }

    /**
     * Looks up a consumable item by id.
     *
     * @param id the item's id
     * @return the item, or null if no consumable has that id
     */
    public Item consumable(String id) {
        return consumables.get(id);
    }
}
