package com.cse351.rpg.combat;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitType;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/** A tiny Unit for combat tests. Its stats come straight from its UnitType, and a test sets its action. */
class FakeUnit extends Unit {

    private BiFunction<Unit, BattleContext, BattleAction> brain = (self, ctx) -> null;
    private int turnsTaken;

    FakeUnit(String name, UnitType type) {
        super(name, type, 1);
    }

    private FakeUnit(FakeUnit other) {
        super(other);
        this.brain = other.brain;
    }

    /** Makes a UnitType with the given id and stats. Strength is the attack power. */
    static UnitType type(String id, int strength, int dexterity, int vitality, int defense) {
        return new UnitType(id, id, Map.of(StatType.STRENGTH, strength, StatType.DEXTERITY, dexterity,
                StatType.VITALITY, vitality, StatType.DEFENSE, defense), Map.of(), Map.of(), List.of(), 10);
    }

    static FakeUnit hero(String name, int strength, int dexterity, int vitality, int defense) {
        return new FakeUnit(name, type("hero." + name.toLowerCase(), strength, dexterity, vitality, defense));
    }

    static FakeUnit enemy(String name, int strength, int dexterity, int vitality, int defense) {
        return new FakeUnit(name, type("enemy." + name.toLowerCase(), strength, dexterity, vitality, defense));
    }

    /** Sets what the unit does on its turn. */
    FakeUnit acting(BiFunction<Unit, BattleContext, BattleAction> brain) {
        this.brain = brain;
        return this;
    }

    /** Makes the unit hit the first standing opponent with physical damage equal to its Strength. */
    FakeUnit attacking() {
        return acting((self, ctx) -> action(self, "Attack", c -> c.opponentsOf(self).stream()
                .filter(target -> !target.isKnockedOut()).findFirst()
                .ifPresent(target -> c.dealDamage(self, target, DamageType.PHYSICAL,
                        self.getAttackPower(DamageType.PHYSICAL)))));
    }

    int getTurnsTaken() {
        return turnsTaken;
    }

    /** Builds a named BattleAction from a lambda. */
    static BattleAction action(Unit user, String name, Consumer<BattleContext> body) {
        return new BattleAction() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public Unit getUser() {
                return user;
            }

            @Override
            public void execute(BattleContext ctx) {
                body.accept(ctx);
            }
        };
    }

    @Override
    public List<Skill> getSkills() {
        return List.of();
    }

    @Override
    public int getAttackPower(DamageType type) {
        return getStats().get(StatType.STRENGTH);
    }

    @Override
    public BattleAction decideAction(BattleContext ctx, PlayerInput input) {
        turnsTaken++;
        return brain.apply(this, ctx);
    }

    @Override
    protected StatSource buildStats() {
        Map<StatType, Integer> base = getType().statsAt(getLevel());
        return stat -> base.getOrDefault(stat, 0);
    }

    @Override
    public Unit copy() {
        return new FakeUnit(this);
    }
}
