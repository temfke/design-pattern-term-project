package com.cse351.rpg.ui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.hero.SkillLoadout;
import com.cse351.rpg.hero.SkillTree;

/**
 * Console screen where the player views the skill tree, unlocks skills
 * with skill points, places unlocked skills in the Skills menu slots and
 * empties slots.
 *
 * It only handles input and output. The rules (cost, requirements,
 * unlocked-only equipping) are enforced by Hero and SkillTree. Hero has
 * no EventBus, so this screen publishes SKILL_UNLOCKED, and ConsoleView
 * prints it.
 */
public class SkillTreeScreen {
    // Menu choice that leaves the current menu
    private static final int BACK = 0;
    private static final int MENU_VIEW = 1;
    private static final int MENU_UNLOCK = 2;
    private static final int MENU_LOADOUT = 3;
    // Used when the input is not a number
    private static final int INVALID = -1;
    // Shown for a slot that holds no skill
    private static final String EMPTY = "(empty)";

    // Reads the player's input
    private final Scanner scanner;
    // Used to publish SKILL_UNLOCKED
    private final EventBus eventBus;

    /**
     * Creates the skill tree screen.
     *
     * @param scanner  reads the player's input
     * @param eventBus the bus SKILL_UNLOCKED is published on
     */
    public SkillTreeScreen(Scanner scanner, EventBus eventBus) {
        this.scanner = scanner;
        this.eventBus = eventBus;
    }

    /**
     * Opens the skill tree screen for a hero and stays open until the
     * player chooses to leave.
     *
     * @param hero the hero whose skills are managed
     * @throws IllegalStateException if the console input was closed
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
            choice = readNumber();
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
        int pick = readNumber();
        if (pick >= 1 && pick <= options.size()) {
            Skill chosen = options.get(pick - 1);
            if (hero.unlockSkill(chosen.getId())) {
                eventBus.publish(new GameEvent(EventType.SKILL_UNLOCKED,
                        hero.getName() + " unlocks " + chosen.getName() + ".", hero, chosen.getUnlockCost()));
            }
        }
    }

    // Shows every slot by its number, empty ones too, and lets the player change one
    private void loadoutMenu(Hero hero) {
        if (hero.getSkillTree().getUnlocked().isEmpty()) {
            System.out.println("You have no unlocked skills yet.");
            return;
        }
        StringBuilder slots = new StringBuilder("Skills menu:\n");
        for (int i = 0; i < SkillLoadout.SLOT_COUNT; i++) {
            Skill inSlot = hero.getSkillInSlot(i);
            slots.append("  ").append(i + 1).append(") ")
                    .append(inSlot == null ? EMPTY : inSlot.getName()).append('\n');
        }
        slots.append("Which slot (1-").append(SkillLoadout.SLOT_COUNT)
                .append(", ").append(BACK).append(" to go back)?");
        System.out.println(slots);
        int slot = readNumber();
        if (slot >= 1 && slot <= SkillLoadout.SLOT_COUNT) {
            slotMenu(hero, slot - 1);
        }
    }

    /*
     * Lets the player put an unlocked skill that is in no slot yet into the
     * slot, or empty the slot if it holds a skill. To move a skill, the player
     * empties its old slot first.
     */
    private void slotMenu(Hero hero, int slot) {
        Set<String> equippedIds = new HashSet<>();
        for (Skill skill : hero.getSkills()) {
            equippedIds.add(skill.getId());
        }
        List<Skill> choices = new ArrayList<>();
        for (Skill skill : hero.getSkillTree().getUnlocked()) {
            if (!equippedIds.contains(skill.getId())) {
                choices.add(skill);
            }
        }
        boolean filled = hero.getSkillInSlot(slot) != null;
        int emptyOption = choices.size() + 1;
        StringBuilder list = new StringBuilder("Put which skill in slot ").append(slot + 1).append("?\n");
        if (choices.isEmpty()) {
            list.append("(every unlocked skill is already in a slot)\n");
        }
        for (int i = 0; i < choices.size(); i++) {
            list.append(i + 1).append(") ").append(choices.get(i).getName()).append('\n');
        }
        if (filled) {
            list.append(emptyOption).append(") Empty this slot\n");
        }
        list.append(BACK).append(") Back");
        System.out.println(list);
        int pick = readNumber();
        if (pick >= 1 && pick <= choices.size()) {
            Skill chosen = choices.get(pick - 1);
            if (hero.equipSkill(slot, chosen.getId())) {
                System.out.println(chosen.getName() + " is now in slot " + (slot + 1) + ".");
            }
        } else if (filled && pick == emptyOption) {
            hero.unequipSkill(slot);
            System.out.println("Slot " + (slot + 1) + " is now empty.");
        }
    }

    /*
     * Reads one line as a number, or returns INVALID if it is not a number.
     * Throws IllegalStateException if the console input was closed, the same
     * way ConsoleInput does.
     */
    private int readNumber() {
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("The console input was closed");
        }
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return INVALID;
        }
    }
}
