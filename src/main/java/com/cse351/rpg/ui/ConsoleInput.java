package com.cse351.rpg.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.cse351.rpg.action.AttackAction;
import com.cse351.rpg.action.UseItemAction;
import com.cse351.rpg.action.UseSkillAction;
import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.Item;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.item.ItemCatalog;

/**
 * Reads the player's choices from the console: the battle menu
 * (1) Attack, 2) Skills, 3) Items), the target picked by the TargetType,
 * the party before a level and any titled menu.
 *
 * It only builds the commands. Battle runs them with execute(ctx).
 * Pattern: Command, role: Client (creates the ConcreteCommands).
 */
public class ConsoleInput implements PlayerInput {
    // Battle menu options, by their index in BATTLE_MENU
    private static final int MENU_ATTACK = 0;
    private static final int MENU_SKILLS = 1;
    private static final List<String> BATTLE_MENU = List.of("Attack", "Skills", "Items");
    // Last option of every sub-menu, goes back to the battle menu
    private static final String BACK = "Back";
    // Used when the typed line is not a number
    private static final int INVALID = -1;

    // Reads the player's input, shared with SkillTreeScreen
    private final Scanner scanner;
    // Turns the inventory's item ids into Item objects
    private final ItemCatalog items;

    /**
     * Creates the console input.
     *
     * @param scanner reads the player's input
     * @param items   used to look up the consumables in the inventory
     */
    public ConsoleInput(Scanner scanner, ItemCatalog items) {
        this.scanner = scanner;
        this.items = items;
    }

    /**
     * Shows the battle menu until the player picks a complete action.
     * Choosing Back in a sub-menu returns to this menu.
     */
    @Override
    public BattleAction chooseAction(Unit hero, BattleContext ctx) {
        BattleAction action = null;
        while (action == null) {
            int choice = chooseOption("What will " + hero.getName() + " do?", BATTLE_MENU);
            if (choice == MENU_ATTACK) {
                List<Unit> targets = pickTargets(TargetType.SINGLE_ENEMY, hero, ctx);
                action = targets.isEmpty() ? null : new AttackAction(hero, targets.get(0));
            } else if (choice == MENU_SKILLS) {
                action = skillsMenu(hero, ctx);
            } else {
                action = itemsMenu(hero, ctx);
            }
        }
        return action;
    }

    // Lists the equipped skills and returns the chosen one, or null to go back
    private BattleAction skillsMenu(Unit hero, BattleContext ctx) {
        List<Skill> skills = hero.getSkills();
        if (skills.isEmpty()) {
            System.out.println("No skills are equipped.");
            return null;
        }
        List<String> options = new ArrayList<>();
        for (Skill skill : skills) {
            options.add(skill.getName() + " - " + skill.getApCost() + " AP"
                    + (skill.canUse(hero) ? "" : " (not enough AP)")
                    + ": " + skill.getDescription());
        }
        options.add(BACK);
        String title = "Skills (AP " + hero.getAp() + "/" + Unit.MAX_AP + ")";
        int pick = chooseOption(title, options);
        if (pick == skills.size()) {
            return null;
        }
        Skill skill = skills.get(pick);
        if (!skill.canUse(hero)) {
            System.out.println("Not enough AP for " + skill.getName() + ".");
            return null;
        }
        List<Unit> targets = pickTargets(skill.getTargetType(), hero, ctx);
        return targets.isEmpty() ? null : new UseSkillAction(hero, skill, targets);
    }

    // Lists the consumables in the inventory and returns the chosen one, or null to go back
    private BattleAction itemsMenu(Unit hero, BattleContext ctx) {
        List<Item> owned = new ArrayList<>();
        List<String> options = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : ctx.getInventory().getCounts().entrySet()) {
            Item item = items.consumable(entry.getKey());
            if (item != null && entry.getValue() > 0) {
                owned.add(item);
                options.add(item.getName() + " x" + entry.getValue() + ": " + item.getDescription());
            }
        }
        if (owned.isEmpty()) {
            System.out.println("The inventory is empty.");
            return null;
        }
        options.add(BACK);
        int pick = chooseOption("Items", options);
        if (pick == owned.size()) {
            return null;
        }
        Item item = owned.get(pick);
        // An item is used on one unit, so group target types ask for one unit
        TargetType type = item.getTargetType();
        if (type == TargetType.ALL_ENEMIES) {
            type = TargetType.SINGLE_ENEMY;
        } else if (type == TargetType.ALL_ALLIES) {
            type = TargetType.SINGLE_ALLY;
        }
        List<Unit> targets = pickTargets(type, hero, ctx);
        return targets.isEmpty() ? null : new UseItemAction(hero, item, targets.get(0));
    }

    /*
     * Returns the units a skill, item or attack with this target type is used on.
     * Single targets are asked from the player. An empty list means the player
     * went back or there is no valid target.
     */
    private List<Unit> pickTargets(TargetType type, Unit user, BattleContext ctx) {
        if (type == TargetType.SELF) {
            return List.of(user);
        }
        boolean enemySide = type == TargetType.SINGLE_ENEMY || type == TargetType.ALL_ENEMIES;
        List<Unit> side = enemySide ? ctx.opponentsOf(user) : ctx.alliesOf(user);
        boolean wantKnockedOut = type == TargetType.KNOCKED_OUT_ALLY;
        List<Unit> candidates = new ArrayList<>();
        List<String> options = new ArrayList<>();
        for (Unit unit : side) {
            if (unit.isKnockedOut() == wantKnockedOut) {
                candidates.add(unit);
                options.add(unit.getName() + " (HP " + unit.getCurrentHp() + "/" + unit.getMaxHp() + ")");
            }
        }
        if (candidates.isEmpty()) {
            System.out.println("There is no valid target.");
            return List.of();
        }
        if (type == TargetType.ALL_ENEMIES || type == TargetType.ALL_ALLIES) {
            return candidates;
        }
        options.add(BACK);
        int pick = chooseOption("Choose a target", options);
        return pick == candidates.size() ? List.of() : List.of(candidates.get(pick));
    }

    /**
     * Asks the player to pick size heroes from the roster, one at a time.
     * If the roster has size heroes or fewer, all of them are taken.
     */
    @Override
    public List<Unit> chooseParty(List<Unit> roster, int size) {
        if (roster.size() <= size) {
            return new ArrayList<>(roster);
        }
        List<Unit> remaining = new ArrayList<>(roster);
        List<Unit> party = new ArrayList<>();
        while (party.size() < size) {
            List<String> names = new ArrayList<>();
            for (Unit unit : remaining) {
                names.add(unit.getName() + " (level " + unit.getLevel() + ")");
            }
            String title = "Choose hero " + (party.size() + 1) + " of " + size;
            party.add(remaining.remove(chooseOption(title, names)));
        }
        return party;
    }

    /**
     * Shows a numbered menu (starting at 1) and asks again until the
     * player picks a valid option.
     *
     * @return the 0-based index of the chosen option
     */
    @Override
    public int chooseOption(String title, List<String> options) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("A menu needs at least one option");
        }
        StringBuilder menu = new StringBuilder("\n").append(title).append('\n');
        for (int i = 0; i < options.size(); i++) {
            menu.append(i + 1).append(") ").append(options.get(i)).append('\n');
        }
        menu.append("> ");
        int pick = INVALID;
        while (pick < 1 || pick > options.size()) {
            System.out.print(menu);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("The console input was closed");
            }
            try {
                pick = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                pick = INVALID;
            }
        }
        return pick - 1;
    }
}
