package com.cse351.rpg.game;

import com.cse351.rpg.action.AttackAction;
import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.data.ItemContent;
import com.cse351.rpg.save.GameSave;
import com.cse351.rpg.save.SaveManager;
import com.cse351.rpg.ui.SkillTreeScreen;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plays the game flow with a scripted player instead of the console. */
class GameTest {

    @TempDir
    private Path folder;

    private final List<GameEvent> events = new ArrayList<>();

    /** Picks menu options by their text, and either attacks or does nothing in battle. */
    private static final class ScriptedPlayer implements PlayerInput {
        private final Deque<String> menuChoices;
        private final boolean fights;

        private ScriptedPlayer(boolean fights, String... menuChoices) {
            this.fights = fights;
            this.menuChoices = new ArrayDeque<>(List.of(menuChoices));
        }

        @Override
        public BattleAction chooseAction(Unit hero, BattleContext ctx) {
            if (!fights) {
                return null;
            }
            Unit target = ctx.opponentsOf(hero).stream().filter(u -> !u.isKnockedOut()).findFirst().orElseThrow();
            return new AttackAction(hero, target);
        }

        @Override
        public List<Unit> chooseParty(List<Unit> roster, int size) {
            return roster.subList(0, Math.min(size, roster.size()));
        }

        @Override
        public int chooseOption(String title, List<String> options) {
            String wanted = menuChoices.remove();
            for (int i = 0; i < options.size(); i++) {
                if (options.get(i).startsWith(wanted)) {
                    return i;
                }
            }
            throw new AssertionError("No option " + wanted + " in " + title + " " + options);
        }
    }

    private void play(ScriptedPlayer player, SaveManager saves) {
        play(player, saves, "");
    }

    private void play(ScriptedPlayer player, SaveManager saves, String skillScreenInput) {
        EventBus eventBus = new EventBus();
        eventBus.subscribe(events::add);
        new Game(player, new SkillTreeScreen(new Scanner(skillScreenInput), eventBus), saves,
                ItemContent.createCatalog(), eventBus, new Random(1)).start();
        assertTrue(player.menuChoices.isEmpty(), "Unused choices: " + player.menuChoices);
    }

    private long count(EventType type) {
        return events.stream().filter(event -> event.type() == type).count();
    }

    @Test
    void shouldAutoSaveAndContinueWhenLevelIsWon() {
        SaveManager saves = new SaveManager(folder.resolve("save.dat"));

        play(new ScriptedPlayer(true, "New game", "Main menu", "Quit"), saves);
        GameSave first = saves.read();
        play(new ScriptedPlayer(true, "Continue", "Main menu", "Quit"), saves);

        assertEquals(2, first.getLevelNumber());
        assertTrue(first.getRoster().get(0).xp() > 0);
        assertEquals(3, saves.read().getLevelNumber());
        assertEquals(2, count(EventType.LEVEL_CLEARED));
        assertTrue(count(EventType.XP_GAINED) > 0);
        assertTrue(saves.read().getRoster().stream().anyMatch(hero -> hero.templateId().equals("hero.ranger")));
    }

    @Test
    void shouldOpenEquipmentFromCampWhenLevelIsWon() {
        SaveManager saves = new SaveManager(folder.resolve("save.dat"));

        play(new ScriptedPlayer(true, "New game", "Equipment", "Knight", "Done", "Main menu", "Quit"), saves);

        // One save for the cleared level and one after the equipment screen closes.
        assertEquals(2, count(EventType.GAME_SAVED));
    }

    @Test
    void shouldSayOnePointWhenHeroHasOneSkillPoint() {
        SaveManager saves = new SaveManager(folder.resolve("save.dat"));

        // "0" is the Done choice of the skill tree screen.
        play(new ScriptedPlayer(true, "New game", "Fight level 2", "Skill tree", "Knight (level 2, 1 point)",
                "Main menu", "Quit"), saves, "0\n");

        assertEquals(3, count(EventType.GAME_SAVED));
    }

    @Test
    void shouldRetryFromCheckpointWhenPartyIsDefeated() {
        SaveManager saves = new SaveManager(folder.resolve("save.dat"));

        play(new ScriptedPlayer(false, "New game", "Retry", "Main menu", "Quit"), saves);

        assertEquals(2, count(EventType.BATTLE_LOST));
        assertFalse(saves.hasSave());
    }
}
