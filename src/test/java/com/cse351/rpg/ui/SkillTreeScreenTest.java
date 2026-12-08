package com.cse351.rpg.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.core.UnitType;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.hero.LevelCurve;
import com.cse351.rpg.hero.SkillTree;
import com.cse351.rpg.item.ItemCatalog;

class SkillTreeScreenTest {
    private static final Skill SLASH = skill("skill.slash", "Slash");
    private static final Skill GUARD = skill("skill.guard", "Guard");
    private static final Skill CLEAVE = skill("skill.cleave", "Cleave");

    private final EventBus eventBus = new EventBus();
    private final List<GameEvent> events = new ArrayList<>();

    SkillTreeScreenTest() {
        eventBus.subscribe(events::add);
    }

    // A skill that costs 1 point and needs no other skill
    private static Skill skill(String id, String name) {
        return new Skill(id, name, "", 1, TargetType.SELF, List.of(), 1, List.of());
    }

    // A level 1 Knight who can learn Slash, Guard and Cleave, with the given ones unlocked
    private static Hero knight(String... unlockedIds) {
        UnitType type = new UnitType("hero.knight", "Knight",
                Map.of(StatType.STRENGTH, 20, StatType.DEFENSE, 10, StatType.VITALITY, 10),
                Map.of(), Map.of(), List.of(), 0);
        Map<String, Skill> all = new LinkedHashMap<>();
        for (Skill skill : List.of(SLASH, GUARD, CLEAVE)) {
            all.put(skill.getId(), skill);
        }
        return new Hero("Knight", type, 1, new ItemCatalog(Map.of(), Map.of(), Map.of()),
                new SkillTree(all, new LinkedHashSet<>(List.of(unlockedIds))));
    }

    // Opens the screen on the typed lines, checks that every line was read and returns what was printed
    private String open(Hero hero, String... lines) {
        Scanner scanner = new Scanner(String.join("\n", lines) + "\n");
        String printed = run(hero, scanner);
        assertFalse(scanner.hasNextLine(), "Unread input left");
        return printed;
    }

    // Opens the screen and returns what it printed, without showing it in the test output
    private String run(Hero hero, Scanner scanner) {
        PrintStream console = System.out;
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        System.setOut(new PrintStream(printed, true, StandardCharsets.UTF_8));
        try {
            new SkillTreeScreen(scanner, eventBus).open(hero);
        } finally {
            System.setOut(console);
        }
        return printed.toString(StandardCharsets.UTF_8);
    }

    @Test
    void shouldPublishSkillUnlockedWhenSkillIsUnlocked() {
        Hero knight = knight();
        knight.gainXp(LevelCurve.xpToNext(knight.getLevel()));

        // Unlock a skill, the first one (Slash), Done
        open(knight, "2", "1", "0");

        assertTrue(knight.getSkillTree().isUnlocked("skill.slash"));
        assertEquals(1, events.size());
        GameEvent event = events.get(0);
        assertEquals(EventType.SKILL_UNLOCKED, event.type());
        assertEquals("Knight unlocks Slash.", event.message());
        assertSame(knight, event.source());
        assertEquals(1, event.amount());
    }

    @Test
    void shouldNotPublishSkillUnlockedWhenPlayerGoesBack() {
        Hero knight = knight();
        knight.gainXp(LevelCurve.xpToNext(knight.getLevel()));

        // Unlock a skill, Back, Done
        open(knight, "2", "0", "0");

        assertEquals(List.of(), events);
        assertEquals(1, knight.getSkillPoints());
    }

    @Test
    void shouldShowEverySlotByItsNumberWhenAnEarlierSlotIsEmpty() {
        Hero knight = knight("skill.slash", "skill.guard");
        knight.equipSkill(1, "skill.guard");

        // Change Skills menu, Back, Done
        String printed = open(knight, "3", "0", "0");

        assertTrue(printed.contains("1) (empty)"), printed);
        assertTrue(printed.contains("2) Guard"), printed);
    }

    @Test
    void shouldEmptySlotWhenEmptyIsPicked() {
        Hero knight = knight("skill.slash", "skill.guard");
        knight.equipSkill(0, "skill.slash");
        knight.equipSkill(1, "skill.guard");

        // Change Skills menu, slot 1, Empty this slot (option 1: every unlocked skill is in a slot), Done
        String printed = open(knight, "3", "1", "1", "0");

        assertNull(knight.getSkillInSlot(0));
        assertSame(GUARD, knight.getSkillInSlot(1));
        assertTrue(printed.contains("Slot 1 is now empty."), printed);
    }

    @Test
    void shouldNotOfferSkillWhenItIsAlreadyInASlot() {
        Hero knight = knight("skill.slash", "skill.cleave");
        knight.equipSkill(0, "skill.slash");

        // Change Skills menu, slot 2, the first offered skill, Done
        open(knight, "3", "2", "1", "0");

        assertSame(SLASH, knight.getSkillInSlot(0));
        assertSame(CLEAVE, knight.getSkillInSlot(1));
    }

    @Test
    void shouldMoveSkillToAnotherSlotWhenItsOldSlotIsEmptiedFirst() {
        Hero knight = knight("skill.slash", "skill.guard");
        knight.equipSkill(0, "skill.slash");
        knight.equipSkill(1, "skill.guard");

        // Empty slot 1, then put Slash (the only free skill) in slot 3, Done
        open(knight, "3", "1", "1", "3", "3", "1", "0");

        assertNull(knight.getSkillInSlot(0));
        assertSame(GUARD, knight.getSkillInSlot(1));
        assertSame(SLASH, knight.getSkillInSlot(2));
    }

    @Test
    void shouldThrowIllegalStateWhenConsoleInputIsClosed() {
        Hero knight = knight();

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> run(knight, new Scanner("")));

        assertEquals("The console input was closed", error.getMessage());
    }
}
