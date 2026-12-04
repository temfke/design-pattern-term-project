package com.cse351.rpg.status;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.Unit;

import java.util.ArrayList;
import java.util.List;

/** A battle context for status tests that only records published events. */
class FakeBattleContext implements BattleContext {

    private final EventBus eventBus = new EventBus();
    private final List<GameEvent> events = new ArrayList<>();

    FakeBattleContext() {
        eventBus.subscribe(events::add);
    }

    List<GameEvent> getEvents() {
        return events;
    }

    @Override
    public List<Unit> getHeroes() {
        return List.of();
    }

    @Override
    public List<Unit> getEnemies() {
        return List.of();
    }

    @Override
    public List<Unit> alliesOf(Unit unit) {
        return List.of();
    }

    @Override
    public List<Unit> opponentsOf(Unit unit) {
        return List.of();
    }

    @Override
    public Inventory getInventory() {
        return new Inventory();
    }

    @Override
    public EventBus getEventBus() {
        return eventBus;
    }

    @Override
    public int dealDamage(Unit from, Unit to, DamageType type, int power) {
        throw new UnsupportedOperationException("Statuses in these tests must not call dealDamage");
    }
}
