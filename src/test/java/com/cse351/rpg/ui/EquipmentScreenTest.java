package com.cse351.rpg.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitType;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.hero.SkillTree;
import com.cse351.rpg.item.Equipment;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.item.ScalingGrade;
import com.cse351.rpg.item.Weapon;

class EquipmentScreenTest {
    private static final Weapon IRON_SWORD = new Weapon("weapon.iron_sword", "Iron Sword", 5,
            Map.of(StatType.STRENGTH, ScalingGrade.A));
    private static final Weapon STEEL_SWORD = new Weapon("weapon.steel_sword", "Steel Sword", 9,
            Map.of(StatType.STRENGTH, ScalingGrade.A));
    private static final Equipment IRON_RING = new Equipment("equip.iron_ring", "Iron Ring",
            Map.of(StatType.DEFENSE, 5));
    private static final ItemCatalog ITEMS = new ItemCatalog(
            Map.of(IRON_SWORD.getId(), IRON_SWORD, STEEL_SWORD.getId(), STEEL_SWORD),
            Map.of(IRON_RING.getId(), IRON_RING), Map.of());

    /** Picks menu options by the start of their text and remembers every menu it was shown. */
    private static final class ScriptedInput implements PlayerInput {
        private final Deque<String> choices;
        private final List<String> titles = new ArrayList<>();
        private final List<List<String>> menus = new ArrayList<>();

        private ScriptedInput(String... choices) {
            this.choices = new ArrayDeque<>(List.of(choices));
        }

        @Override
        public BattleAction chooseAction(Unit hero, BattleContext ctx) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Unit> chooseParty(List<Unit> roster, int size) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int chooseOption(String title, List<String> options) {
            titles.add(title);
            menus.add(List.copyOf(options));
            String wanted = choices.remove();
            for (int i = 0; i < options.size(); i++) {
                if (options.get(i).startsWith(wanted)) {
                    return i;
                }
            }
            throw new AssertionError("No option " + wanted + " in " + title + " " + options);
        }
    }

    private static Hero hero(String name) {
        UnitType type = new UnitType("hero." + name, name,
                Map.of(StatType.STRENGTH, 20, StatType.DEFENSE, 10, StatType.VITALITY, 10),
                Map.of(), Map.of(), List.of(), 0);
        Hero hero = new Hero(name, type, 1, ITEMS, new SkillTree(Map.of(), Set.of()));
        hero.equipWeapon(IRON_SWORD);
        return hero;
    }

    private static ScriptedInput open(Hero hero, List<Hero> roster, List<String> owned, String... choices) {
        ScriptedInput input = new ScriptedInput(choices);
        new EquipmentScreen(input, ITEMS).open(hero, roster, owned);
        assertTrue(input.choices.isEmpty(), "Unused choices: " + input.choices);
        return input;
    }

    @Test
    void shouldEquipOwnedWeaponWhenPicked() {
        Hero knight = hero("Knight");

        open(knight, List.of(knight), List.of("weapon.iron_sword", "weapon.steel_sword"),
                "Weapon", "Steel Sword", "Done");

        assertEquals(STEEL_SWORD, knight.getWeapon());
    }

    @Test
    void shouldPutRingInChosenSlotWhenPicked() {
        Hero knight = hero("Knight");

        open(knight, List.of(knight), List.of("weapon.iron_sword", "equip.iron_ring"),
                "Slot 2", "Iron Ring", "Done");

        assertNull(knight.getEquipment(0));
        assertEquals(IRON_RING, knight.getEquipment(1));
    }

    @Test
    void shouldEmptySlotWhenEmptyIsPicked() {
        Hero knight = hero("Knight");
        knight.equipItem(0, IRON_RING);

        open(knight, List.of(knight), List.of("weapon.iron_sword", "equip.iron_ring"),
                "Slot 1", "Empty this slot", "Done");

        assertNull(knight.getEquipment(0));
    }

    @Test
    void shouldNotOfferItemWhenAnotherHeroWearsIt() {
        Hero knight = hero("Knight");
        Hero ranger = hero("Ranger");
        ranger.equipItem(0, IRON_RING);
        List<String> owned = List.of("weapon.iron_sword", "weapon.iron_sword", "equip.iron_ring");

        ScriptedInput input = open(knight, List.of(knight, ranger), owned, "Slot 1", "Back", "Done");

        assertFalse(input.menus.get(1).contains("Iron Ring"));
        assertEquals(IRON_RING, ranger.getEquipment(0));
    }

    @Test
    void shouldOfferItemWhenPlayerOwnsASecondCopy() {
        Hero knight = hero("Knight");
        Hero ranger = hero("Ranger");
        ranger.equipItem(0, IRON_RING);
        List<String> owned = List.of("weapon.iron_sword", "weapon.iron_sword",
                "equip.iron_ring", "equip.iron_ring");

        open(knight, List.of(knight, ranger), owned, "Slot 1", "Iron Ring", "Done");

        assertEquals(IRON_RING, knight.getEquipment(0));
        assertEquals(IRON_RING, ranger.getEquipment(0));
    }

    @Test
    void shouldNotOfferWeaponWhenTheOnlyCopyIsWornByAnotherHero() {
        Hero knight = hero("Knight");
        Hero ranger = hero("Ranger");
        ranger.equipWeapon(STEEL_SWORD);
        List<String> owned = List.of("weapon.iron_sword", "weapon.steel_sword");

        ScriptedInput input = open(knight, List.of(knight, ranger), owned, "Weapon", "Back", "Done");

        assertEquals(List.of("Back"), input.menus.get(1));
    }

    @Test
    void shouldRaiseStatWhenEquipmentIsEquipped() {
        Hero knight = hero("Knight");

        ScriptedInput input = open(knight, List.of(knight), List.of("weapon.iron_sword", "equip.iron_ring"),
                "Slot 1", "Iron Ring", "Done");

        assertEquals(15, knight.getStats().get(StatType.DEFENSE));
        assertTrue(input.titles.get(0).contains("DEF 10"));
        assertTrue(input.titles.get(2).contains("DEF 15"));
    }
}
