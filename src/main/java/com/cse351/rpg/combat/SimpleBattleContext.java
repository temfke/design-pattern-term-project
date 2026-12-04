package com.cse351.rpg.combat;

import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.Unit;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The battle as effects, actions, enemy AI and player input see it: the two sides, the shared
 * inventory, the event bus and the damage formula. Battle creates one per battle.
 */
public class SimpleBattleContext implements BattleContext {

    private final List<Unit> heroes;
    private final List<Unit> enemies;
    private final Inventory inventory;
    private final EventBus eventBus;
    private final DamageCalculator damage;

    public SimpleBattleContext(List<Unit> heroes, List<Unit> enemies, Inventory inventory, EventBus eventBus) {
        this(heroes, enemies, inventory, eventBus, new DamageCalculator());
    }

    public SimpleBattleContext(List<Unit> heroes, List<Unit> enemies, Inventory inventory, EventBus eventBus,
                               DamageCalculator damage) {
        this.heroes = List.copyOf(heroes);
        this.enemies = List.copyOf(enemies);
        this.inventory = inventory;
        this.eventBus = eventBus;
        this.damage = damage;
    }

    /** Returns every hero in the battle, knocked out or not, read-only. */
    @Override
    public List<Unit> getHeroes() {
        return heroes;
    }

    /** Returns every enemy in the battle, knocked out or not, read-only. */
    @Override
    public List<Unit> getEnemies() {
        return enemies;
    }

    /** Returns the unit's side, including the unit itself, or an empty list if it is not in this battle. */
    @Override
    public List<Unit> alliesOf(Unit unit) {
        if (heroes.contains(unit)) {
            return heroes;
        }
        return enemies.contains(unit) ? enemies : Collections.emptyList();
    }

    /** Returns the other side from the unit, or an empty list if it is not in this battle. */
    @Override
    public List<Unit> opponentsOf(Unit unit) {
        if (heroes.contains(unit)) {
            return enemies;
        }
        return enemies.contains(unit) ? heroes : Collections.emptyList();
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public EventBus getEventBus() {
        return eventBus;
    }

    /**
     * Runs the damage formula, takes the HP off the target and publishes DAMAGE_DEALT with the
     * target as the event's unit. A knocked-out target takes no damage. Battle knocks out units
     * that reach 0 HP. Returns the HP the target actually lost.
     */
    @Override
    public int dealDamage(Unit from, Unit to, DamageType type, int power) {
        if (to.isKnockedOut()) {
            return 0;
        }
        int dealt = to.takeDamage(damage.calculate(from, to, type, power));
        String message = to.getName() + " takes " + dealt + " " + type.name().toLowerCase(Locale.ROOT)
                + " damage from " + from.getName() + ".";
        eventBus.publish(new GameEvent(EventType.DAMAGE_DEALT, message, to, dealt));
        return dealt;
    }
}
