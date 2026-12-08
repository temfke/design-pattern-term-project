package com.cse351.rpg.game;

import com.cse351.rpg.combat.Battle;
import com.cse351.rpg.combat.BattleResult;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.data.ItemContent;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import com.cse351.rpg.hero.ExperienceSystem;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.level.LevelCatalog;
import com.cse351.rpg.level.LevelDefinition;
import com.cse351.rpg.prototype.PrototypeRegistry;
import com.cse351.rpg.reward.RewardTable;
import com.cse351.rpg.save.GameProgress;
import com.cse351.rpg.save.GameSave;
import com.cse351.rpg.save.SaveManager;
import com.cse351.rpg.ui.ConsoleInput;
import com.cse351.rpg.ui.ConsoleView;
import com.cse351.rpg.ui.EquipmentScreen;
import com.cse351.rpg.ui.SkillTreeScreen;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * The game flow: main menu, party selection and the 16-level campaign with rewards, auto-save,
 * the camp (skill tree and equipment) between levels and retrying from the save after a defeat. It wires the parts of
 * all three members together.
 */
public class Game {

    private static final int PARTY_SIZE = 3;
    private static final int STARTING_POTIONS = 3;
    private static final int STARTING_FEATHERS = 1;
    private static final List<String> STARTING_HEROES = List.of("hero.knight", "hero.pyromancer", "hero.cleric");

    private static final String NEW_GAME = "New game";
    private static final String CONTINUE = "Continue";
    private static final String QUIT = "Quit";
    private static final String OK = "OK";
    private static final int FIRST_OPTION = 0;
    // Camp menu positions; option 0 is the next fight.
    private static final int SKILL_TREE_OPTION = 1;
    private static final int EQUIPMENT_OPTION = 2;

    private final PlayerInput input;
    private final SkillTreeScreen skillScreen;
    private final EquipmentScreen equipmentScreen;
    private final SaveManager saves;
    private final ItemCatalog items;
    private final EventBus eventBus;
    private final PrototypeRegistry prototypes;
    private final LevelCatalog levels = new LevelCatalog();
    private final RewardTable rewards;
    private final ExperienceSystem experience;
    private GameProgress progress = new GameProgress();

    /** Creates the game on the real console. */
    public Game() {
        this(new Scanner(System.in), ItemContent.createCatalog());
    }

    private Game(Scanner scanner, ItemCatalog items) {
        this(scanner, items, consoleBus());
    }

    // The skill tree screen publishes SKILL_UNLOCKED on the same bus that ConsoleView listens to.
    private Game(Scanner scanner, ItemCatalog items, EventBus eventBus) {
        this(new ConsoleInput(scanner, items), new SkillTreeScreen(scanner, eventBus), new SaveManager(), items,
                eventBus, new Random());
    }

    /** Takes every outside dependency, so a test can drive the game without a console. */
    Game(PlayerInput input, SkillTreeScreen skillScreen, SaveManager saves, ItemCatalog items,
         EventBus eventBus, Random random) {
        this.input = input;
        this.skillScreen = skillScreen;
        this.equipmentScreen = new EquipmentScreen(input, items);
        this.saves = saves;
        this.items = items;
        this.eventBus = eventBus;
        this.prototypes = new PrototypeRegistry(new UnitTypeRegistry(), new SkillCatalog(), items);
        this.rewards = new RewardTable(random, items, eventBus, prototypes);
        this.experience = new ExperienceSystem(eventBus);
        eventBus.subscribe(experience);
    }

    private static EventBus consoleBus() {
        EventBus bus = new EventBus();
        bus.subscribe(new ConsoleView());
        return bus;
    }

    /** Shows the main menu until the player quits. */
    public void start() {
        while (true) {
            List<String> options = saves.hasSave()
                    ? List.of(NEW_GAME, CONTINUE, QUIT)
                    : List.of(NEW_GAME, QUIT);
            String choice = options.get(input.chooseOption("Main menu", options));
            if (QUIT.equals(choice)) {
                return;
            }
            if (NEW_GAME.equals(choice)) {
                newGame();
            } else {
                continueGame();
            }
        }
    }

    private void newGame() {
        progress = new GameProgress();
        STARTING_HEROES.forEach(id -> progress.addHero(prototypes.newHero(id)));
        progress.getInventory().add("item.potion", STARTING_POTIONS);
        progress.getInventory().add("item.phoenix_feather", STARTING_FEATHERS);
        playCampaign();
    }

    private void continueGame() {
        try {
            progress.restore(saves.read(), prototypes, items);
        } catch (IllegalStateException | IllegalArgumentException e) {
            notice("The save file could not be loaded.");
            return;
        }
        playCampaign();
    }

    /** Plays levels until the campaign is finished or the player goes back to the main menu. */
    private void playCampaign() {
        while (!isFinished()) {
            // The state to retry from: the same as the last auto-save, and it exists on level 1 too.
            GameSave checkpoint = progress.createSave();
            if (playLevel(progress.getCurrentLevel()) == BattleResult.WON) {
                completeLevel();
                if (!isFinished() && !betweenLevels()) {
                    return;
                }
            } else {
                progress.restore(checkpoint, prototypes, items);
                if (input.chooseOption("Defeat!", List.of("Retry from the save", "Main menu")) != FIRST_OPTION) {
                    return;
                }
            }
        }
        notice("You cleared all " + levels.count() + " levels. Congratulations!");
    }

    private boolean isFinished() {
        return progress.getCurrentLevel() > levels.count();
    }

    private BattleResult playLevel(int n) {
        LevelDefinition level = levels.get(n);
        publish(EventType.BATTLE_STARTED, "Level " + n + " of " + levels.count()
                + (level.boss() ? " - BOSS" : ""), n);
        List<Unit> party = input.chooseParty(new ArrayList<>(progress.getRoster()), PARTY_SIZE);
        experience.setParty(party.stream().map(Hero.class::cast).toList());
        List<Unit> enemies = new ArrayList<>();
        level.enemyIds().forEach(id -> enemies.add(prototypes.newEnemy(id, level.enemyLevel())));
        return new Battle(input, eventBus).run(party, enemies, progress.getInventory());
    }

    private void completeLevel() {
        int cleared = progress.getCurrentLevel();
        publish(EventType.LEVEL_CLEARED, "Level " + cleared + " cleared!", cleared);
        rewards.grant(levels.get(cleared), progress);
        progress.advance();
        // Rebuilding the heroes from a memento gives them full HP and clears statuses and buffs.
        progress.restore(progress.createSave(), prototypes, items);
        autoSave();
    }

    /** Lets the player manage skills and gear. Returns false if they go back to the main menu. */
    private boolean betweenLevels() {
        while (true) {
            List<String> options = List.of("Fight level " + progress.getCurrentLevel(),
                    "Skill tree", "Equipment", "Main menu");
            int choice = input.chooseOption("Camp", options);
            if (choice == FIRST_OPTION) {
                return true;
            }
            if (choice == SKILL_TREE_OPTION) {
                skillScreen.open(chooseHero());
            } else if (choice == EQUIPMENT_OPTION) {
                equipmentScreen.open(chooseHero(), progress.getRoster(), progress.getOwnedItemIds());
            } else {
                return false;
            }
            autoSave();
        }
    }

    private Hero chooseHero() {
        List<Hero> roster = progress.getRoster();
        List<String> options = roster.stream().map(Game::describe).toList();
        return roster.get(input.chooseOption("Which hero?", options));
    }

    private static String describe(Hero hero) {
        int points = hero.getSkillPoints();
        return hero.getName() + " (level " + hero.getLevel() + ", "
                + points + (points == 1 ? " point)" : " points)");
    }

    private void autoSave() {
        try {
            saves.write(progress.createSave());
        } catch (UncheckedIOException e) {
            notice("Warning: the game could not be saved.");
            return;
        }
        publish(EventType.GAME_SAVED, "Game saved.", progress.getCurrentLevel());
    }

    private void notice(String message) {
        input.chooseOption(message, List.of(OK));
    }

    private void publish(EventType type, String message, int amount) {
        eventBus.publish(new GameEvent(type, message, null, amount));
    }
}
