package com.cse351.rpg.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.cse351.rpg.core.Skill;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.hero.SkillLoadout;
import com.cse351.rpg.hero.SkillTree;

/**
 * Console screen where the player views the skill tree, unlocks skills
 * with skill points and places unlocked skills in the Skills menu slots.
 *
 * It only handles input and output. The rules (cost, requirements,
 * unlocked-only equipping) are enforced by Hero and SkillTree.
 */
public class SkillTreeScreen {
    // Menu choice that leaves the current menu
    private static final int BACK = 0;
    private static final int MENU_VIEW = 1;
    private static final int MENU_UNLOCK = 2;
    private static final int MENU_LOADOUT = 3;
    // Used when the input is not a number
    private static final int INVALID = -1;

    // Reads the player's input
    private final Scanner scanner;

    /** Creates a screen that reads from the given scanner. */
    public SkillTreeScreen(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Opens the skill tree screen for a hero and stays open until the
     * player chooses to leave.
     *
     * @param hero the hero whose skills are managed
     */
    public void open(Hero hero) {
        int choice = INVALID;
        while (choice != BACK) {
            StringBuilder menu = new StringBuilder();
            menu.append("\n=== Skill tree: ").append(hero.getName())
                    .append(" (level ").append(hero.getLevel()).append(") ===\n");
            menu.append("Skill points: ").append(hero.getSkillPoints()).append('\n');
            menu.append(MENU_VIEW).append(") View all skills\n");
            menu.append(MENU_UNLOCK).append(") Unlock a skill\n");
            menu.append(MENU_LOADOUT).append(") Change Skills menu\n");
            menu.append(BACK).append(") Done");
            System.out.println(menu);
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = INVALID;
            }
            if (choice == MENU_VIEW) {
                showTree(hero);
            } else if (choice == MENU_UNLOCK) {
                unlockMenu(hero);
            } else if (choice == MENU_LOADOUT) {
                loadoutMenu(hero);
            }
        }
    }

    // Lists every skill with its details and lock status
    private void showTree(Hero hero) {
        StringBuilder out = new StringBuilder();
        SkillTree tree = hero.getSkillTree();
        for (Skill skill : tree.getAll()) {
            String status = tree.isUnlocked(skill.getId()) ? "Unlocked" : "Locked";
            out.append('\n').append(skill.getName())
                    .append(" [").append(status).append("]\n");
            out.append("  ").append(skill.getDescription()).append('\n');
            out.append("  AP cost: ").append(skill.getApCost())
                    .append(", unlock cost: ").append(skill.getUnlockCost()).append('\n');
            if (!skill.getRequires().isEmpty()) {
                out.append("  Requires: ")
                        .append(String.join(", ", skill.getRequires())).append('\n');
            }
        }
        System.out.print(out);
    }

    // Lets the player spend skill points on a skill they can unlock now
    private void unlockMenu(Hero hero) {
        SkillTree tree = hero.getSkillTree();
        List<Skill> options = new ArrayList<>();
        for (Skill skill : tree.getAll()) {
            if (tree.canUnlock(skill.getId(), hero.getSkillPoints())) {
                options.add(skill);
            }
        }
        if (options.isEmpty()) {
            System.out.println("No skills can be unlocked right now.");
            return;
        }
        StringBuilder out = new StringBuilder("Unlock which skill?\n");
        for (int i = 0; i < options.size(); i++) {
            out.append(i + 1).append(") ").append(options.get(i).getName())
                    .append(" (cost ").append(options.get(i).getUnlockCost()).append(")\n");
        }
        out.append(BACK).append(") Back");
        System.out.println(out);
        int pick;
        try {
            pick = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            pick = INVALID;
        }
        if (pick >= 1 && pick <= options.size()) {
            Skill chosen = options.get(pick - 1);
            if (hero.unlockSkill(chosen.getId())) {
                System.out.println("Unlocked " + chosen.getName() + ".");
            }
        }
    }

    // Lets the player place an unlocked skill in one of the slots
    private void loadoutMenu(Hero hero) {
        List<Skill> unlocked = hero.getSkillTree().getUnlocked();
        if (unlocked.isEmpty()) {
            System.out.println("You have no unlocked skills yet.");
            return;
        }
        List<Skill> equipped = hero.getSkills();
        StringBuilder slots = new StringBuilder("Skills menu:\n");
        for (int i = 0; i < SkillLoadout.SLOT_COUNT; i++) {
            String name = i < equipped.size() ? equipped.get(i).getName() : "(empty)";
            slots.append("  ").append(i + 1).append(") ").append(name).append('\n');
        }
        slots.append("Which slot (1-").append(SkillLoadout.SLOT_COUNT)
                .append(", ").append(BACK).append(" to go back)?");
        System.out.println(slots);
        int slot;
        try {
            slot = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            slot = INVALID;
        }
        if (slot < 1 || slot > SkillLoadout.SLOT_COUNT) {
            return;
        }
        StringBuilder list = new StringBuilder("Put which skill in slot ")
                .append(slot).append("?\n");
        for (int i = 0; i < unlocked.size(); i++) {
            list.append(i + 1).append(") ").append(unlocked.get(i).getName()).append('\n');
        }
        list.append(BACK).append(") Back");
        System.out.println(list);
        int pick;
        try {
            pick = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            pick = INVALID;
        }
        if (pick >= 1 && pick <= unlocked.size()) {
            Skill chosen = unlocked.get(pick - 1);
            if (hero.equipSkill(slot - 1, chosen.getId())) {
                System.out.println(chosen.getName() + " is now in slot " + slot + ".");
            } else {
                System.out.println("That skill is already in another slot.");
            }
        }
    }
}