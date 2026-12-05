package com.cse351.rpg.effect;

import com.cse351.rpg.combat.SimpleBattleContext;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.state.NormalState;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The real battle context, so damage runs the real formula, that also records every published
 * event. Like Battle, it puts every unit in NormalState at the start.
 */
class RecordingBattleContext extends SimpleBattleContext {

    private final List<GameEvent> events = new ArrayList<>();

    RecordingBattleContext(List<Unit> heroes, List<Unit> enemies) {
        super(heroes, enemies, new Inventory(), new EventBus());
        getEventBus().subscribe(events::add);
        heroes.forEach(unit -> unit.setState(new NormalState()));
        enemies.forEach(unit -> unit.setState(new NormalState()));
    }

    /** Returns every published event of the given type, in order. */
    List<GameEvent> eventsOf(EventType type) {
        return events.stream().filter(event -> event.type() == type).toList();
    }

    /** Returns the one event of the given type, and fails the test if there is not exactly one. */
    GameEvent singleEvent(EventType type) {
        List<GameEvent> matching = eventsOf(type);
        assertEquals(1, matching.size(), "expected exactly one " + type + " event");
        return matching.get(0);
    }
}
