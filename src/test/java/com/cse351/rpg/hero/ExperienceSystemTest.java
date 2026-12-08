package com.cse351.rpg.hero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Unit;

class ExperienceSystemTest {
    private final List<GameEvent> events = new ArrayList<>();
    private final EventBus eventBus = new EventBus();
    private final FakeUnit goblin = new FakeUnit("Goblin");
    private Hero knight;
    private Hero cleric;

    @BeforeEach
    void setUp() {
        knight = TestHeroes.knight();
        cleric = TestHeroes.knight();
        ExperienceSystem experience = new ExperienceSystem(eventBus);
        experience.setParty(List.of(knight, cleric));
        eventBus.subscribe(experience);
        eventBus.subscribe(events::add);
    }

    private void knockOut(Unit source, int xp) {
        eventBus.publish(new GameEvent(EventType.UNIT_KNOCKED_OUT, "down", source, xp));
    }

    private long count(EventType type) {
        return events.stream().filter(event -> event.type() == type).count();
    }

    @Test
    void shouldGiveXpToEveryLivingHeroWhenEnemyIsKnockedOut() {
        knockOut(goblin, 30);

        assertEquals(30, knight.getXp());
        assertEquals(30, cleric.getXp());
        assertEquals(2, count(EventType.XP_GAINED));
    }

    @Test
    void shouldNotGiveXpToKnockedOutHeroWhenEnemyIsKnockedOut() {
        cleric.takeDamage(cleric.getMaxHp());

        knockOut(goblin, 30);

        assertEquals(30, knight.getXp());
        assertEquals(0, cleric.getXp());
        assertEquals(1, count(EventType.XP_GAINED));
    }

    @Test
    void shouldIgnoreKnockOutWhenSourceIsHero() {
        knockOut(cleric, 30);

        assertEquals(0, knight.getXp());
        assertEquals(0, count(EventType.XP_GAINED));
    }

    @Test
    void shouldIgnoreEventWhenTypeIsNotKnockOut() {
        eventBus.publish(new GameEvent(EventType.DAMAGE_DEALT, "hit", goblin, 30));

        assertEquals(0, knight.getXp());
        assertEquals(0, count(EventType.XP_GAINED));
    }

    @Test
    void shouldPublishLevelUpAndAddSkillPointWhenXpReachesNextLevel() {
        knockOut(goblin, LevelCurve.xpToNext(1));

        assertEquals(2, knight.getLevel());
        assertEquals(1, knight.getSkillPoints());
        assertEquals(2, count(EventType.LEVEL_UP));
        assertTrue(events.stream().anyMatch(event -> event.message().equals("Knight reaches level 2!")));
    }
}
