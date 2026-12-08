package com.cse351.rpg.data;

import com.cse351.rpg.core.Item;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.effect.HealEffect;
import com.cse351.rpg.effect.ReviveEffect;
import com.cse351.rpg.item.Equipment;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.item.ScalingGrade;
import com.cse351.rpg.item.Weapon;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The weapons, rings, talismans and consumables of the game. Member 2's ItemCatalog only looks
 * items up and starts empty, so this class fills it.
 */
public final class ItemContent {

    private static final int STARTER_BLADE = 5;
    private static final int STARTER_BOW = 5;
    private static final int STARTER_MACE = 4;
    private static final int STARTER_STAFF = 7;
    private static final int HAMMER_DAMAGE = 6;
    private static final int STEEL_DAMAGE = 14;
    private static final int RUNE_DAMAGE = 18;
    private static final int DRAGON_DAMAGE = 20;

    private static final int RING_BONUS = 5;
    private static final int TALISMAN_BONUS = 6;

    private static final double POTION_HEAL = 0.5;
    private static final double FEATHER_REVIVE = 0.5;

    private ItemContent() {
    }

    /** Returns a catalog holding every item of the game. */
    public static ItemCatalog createCatalog() {
        return new ItemCatalog(weapons(), equipment(), consumables());
    }

    private static Map<String, Weapon> weapons() {
        Map<String, Weapon> weapons = new LinkedHashMap<>();
        addWeapon(weapons, "weapon.iron_sword", "Iron Sword", STARTER_BLADE, ScalingGrade.A);
        addWeapon(weapons, "weapon.hunting_bow", "Hunting Bow", STARTER_BOW, ScalingGrade.A);
        addWeapon(weapons, "weapon.oak_mace", "Oak Mace", STARTER_MACE, ScalingGrade.A);
        addWeapon(weapons, "weapon.ember_staff", "Ember Staff", STARTER_STAFF, ScalingGrade.A);
        addWeapon(weapons, "weapon.war_hammer", "War Hammer", HAMMER_DAMAGE, ScalingGrade.A);
        addWeapon(weapons, "weapon.steel_sword", "Steel Sword", STEEL_DAMAGE, ScalingGrade.A);
        addWeapon(weapons, "weapon.rune_staff", "Rune Staff", RUNE_DAMAGE, ScalingGrade.A);
        addWeapon(weapons, "weapon.dragon_blade", "Dragon Blade", DRAGON_DAMAGE, ScalingGrade.S);
        return weapons;
    }

    private static Map<String, Equipment> equipment() {
        Map<String, Equipment> equipment = new LinkedHashMap<>();
        addEquipment(equipment, "equip.ember_ring", "Ember Ring", StatType.STRENGTH, RING_BONUS);
        addEquipment(equipment, "equip.iron_ring", "Iron Ring", StatType.DEFENSE, RING_BONUS);
        addEquipment(equipment, "equip.swift_ring", "Swift Ring", StatType.DEXTERITY, RING_BONUS);
        addEquipment(equipment, "equip.sage_talisman", "Sage Talisman", StatType.INTELLIGENCE, TALISMAN_BONUS);
        addEquipment(equipment, "equip.life_talisman", "Life Talisman", StatType.VITALITY, TALISMAN_BONUS);
        addEquipment(equipment, "equip.guard_talisman", "Guard Talisman", StatType.DEFENSE, TALISMAN_BONUS);
        return equipment;
    }

    private static Map<String, Item> consumables() {
        Map<String, Item> items = new LinkedHashMap<>();
        items.put("item.potion", new Item("item.potion", "Potion", "Restores half of an ally's HP.",
                TargetType.SINGLE_ALLY, new HealEffect(POTION_HEAL)));
        items.put("item.phoenix_feather", new Item("item.phoenix_feather", "Phoenix Feather",
                "Revives a knocked-out ally.", TargetType.KNOCKED_OUT_ALLY, new ReviveEffect(FEATHER_REVIVE)));
        return items;
    }

    private static void addWeapon(Map<String, Weapon> weapons, String id, String name, int damage,
                                  ScalingGrade strengthGrade) {
        weapons.put(id, new Weapon(id, name, damage, Map.of(StatType.STRENGTH, strengthGrade)));
    }

    private static void addEquipment(Map<String, Equipment> equipment, String id, String name,
                                     StatType stat, int bonus) {
        equipment.put(id, new Equipment(id, name, Map.of(stat, bonus)));
    }
}
