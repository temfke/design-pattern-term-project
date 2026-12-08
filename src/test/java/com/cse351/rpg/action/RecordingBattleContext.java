package com.cse351.rpg.action;

import java.util.ArrayList;
import java.util.List;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.Unit;

/** A battle context that only records dealDamage calls and holds an inventory and an event bus. */
class RecordingBattleContext implements BattleContext {

    /** One recorded dealDamage call. */
    record Hit(Unit from, Unit to, DamageType type, int power) {
    }

    final List<Hit> hits = new ArrayList<>();
    private final Inventory inventory = new Inventory();
    private final EventBus eventBus = new EventBus();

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
        return List.of(unit);
    }

    @Override
    public List<Unit> opponentsOf(Unit unit) {
        return List.of();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public EventBus getEventBus() {
        return eventBus;
    }

    @Override
    public int dealDamage(Unit from, Unit to, DamageType type, int power) {
        hits.add(new Hit(from, to, type, power));
        return power;
    }
}
