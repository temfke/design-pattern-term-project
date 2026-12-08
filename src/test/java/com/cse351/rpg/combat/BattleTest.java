package com.cse351.rpg.combat;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.StatusEffect;
import com.cse351.rpg.core.StatusKind;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitState;
import com.cse351.rpg.effect.ApplyStatusEffect;
import com.cse351.rpg.effect.FreezeEffect;
import com.cse351.rpg.status.BurnStatus;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BattleTest {

    private final EventBus eventBus = new EventBus();
    private final List<GameEvent> events = new ArrayList<>();
    private final Battle battle = new Battle(new DexterityTurnOrder(), new NoInput(), eventBus);

    BattleTest() {
        eventBus.subscribe(events::add);
    }

    @Test
    void shouldReturnWonWhenAllEnemiesAreKnockedOut() {
        FakeUnit knight = FakeUnit.hero("Knight", 50, 9, 10, 0).attacking();
        FakeUnit goblin = FakeUnit.enemy("Goblin", 5, 1, 5, 0).attacking();

        assertEquals(BattleResult.WON, run(knight, goblin));
        assertTrue(goblin.isKnockedOut());
        assertTrue(goblin.getState().isKnockedOut());
        assertEquals(EventType.BATTLE_WON, events.get(events.size() - 1).type());
    }

    @Test
    void shouldReturnLostWhenAllHeroesAreKnockedOut() {
        FakeUnit knight = FakeUnit.hero("Knight", 1, 1, 5, 0).attacking();
        FakeUnit ogre = FakeUnit.enemy("Ogre", 50, 9, 50, 0).attacking();

        assertEquals(BattleResult.LOST, run(knight, ogre));
        assertEquals(EventType.BATTLE_LOST, events.get(events.size() - 1).type());
    }

    @Test
    void shouldStopRightAfterTheWinningAction() {
        FakeUnit knight = FakeUnit.hero("Knight", 50, 9, 10, 0).attacking();
        FakeUnit goblin = FakeUnit.enemy("Goblin", 5, 1, 5, 0).attacking();

        run(knight, goblin);

        assertEquals(0, goblin.getTurnsTaken());
    }

    @Test
    void shouldSetNormalStateAndStartApWhenBattleStarts() {
        FakeUnit knight = FakeUnit.hero("Knight", 50, 9, 10, 0);
        FakeUnit goblin = FakeUnit.enemy("Goblin", 5, 1, 5, 0);
        knight.spendAp(2);
        List<String> seen = new ArrayList<>();
        knight.acting((self, ctx) -> {
            seen.add(self.getState().getName() + " " + self.getAp());
            return FakeUnit.action(self, "Attack", c -> c.dealDamage(self, goblin, DamageType.PHYSICAL, 100));
        });

        run(knight, goblin);

        assertTrue(seen.get(0).endsWith(" " + Unit.START_AP));
        assertTrue(knight.getState().canAct());
    }

    @Test
    void shouldPublishKnockOutWithXpRewardWhenEnemyFalls() {
        FakeUnit knight = FakeUnit.hero("Knight", 50, 9, 10, 0).attacking();
        FakeUnit goblin = FakeUnit.enemy("Goblin", 5, 1, 5, 0).attacking();

        run(knight, goblin);

        GameEvent knockOut = events.stream().filter(e -> e.type() == EventType.UNIT_KNOCKED_OUT).findFirst().orElseThrow();
        assertEquals(goblin, knockOut.source());
        assertEquals(goblin.getType().xpRewardAt(goblin.getLevel()), knockOut.amount());
    }

    @Test
    void shouldSkipTurnWhenStateCannotAct() {
        FakeUnit knight = FakeUnit.hero("Knight", 50, 1, 10, 0).attacking();
        FakeUnit ogre = FakeUnit.enemy("Ogre", 30, 9, 50, 0);
        ogre.acting((self, ctx) -> FakeUnit.action(self, "Freeze and hit", c -> {
            knight.setState(new StuckState());
            c.dealDamage(self, knight, DamageType.ICE, 30);
        }));

        assertEquals(BattleResult.LOST, run(knight, ogre));
        assertEquals(0, knight.getTurnsTaken());
    }

    @Test
    void shouldKnockOutUnitWhenStatusDamageAtTurnStartIsLethal() {
        FakeUnit knight = FakeUnit.hero("Knight", 50, 1, 10, 0).attacking();
        FakeUnit goblin = FakeUnit.enemy("Goblin", 1, 9, 5, 0);
        goblin.acting((self, ctx) -> FakeUnit.action(self, "Ignite", c -> knight.addStatus(new LethalStatus())));

        assertEquals(BattleResult.LOST, run(knight, goblin));
        assertEquals(0, knight.getTurnsTaken());
        assertTrue(knight.getStatuses().isEmpty());
    }

    @Test
    void shouldPublishBuffExpiredWhenBuffRunsOut() {
        FakeUnit knight = FakeUnit.hero("Knight", 10, 9, 10, 0);
        FakeUnit goblin = FakeUnit.enemy("Goblin", 1, 1, 50, 0).attacking();
        knight.applyBuff(BuffType.POWERFUL, 1);
        knight.acting((self, ctx) -> self.getBuffs().isEmpty()
                ? FakeUnit.action(self, "Finish", c -> c.dealDamage(self, goblin, DamageType.PHYSICAL, 1000))
                : FakeUnit.action(self, "Wait", c -> { }));

        run(knight, goblin);

        assertTrue(events.stream().anyMatch(e -> e.type() == EventType.BUFF_EXPIRED && e.source() == knight));
        assertFalse(knight.getBuffs().containsKey(BuffType.POWERFUL));
    }

    @Test
    void shouldRemoveExpiredStatusAtEndOfTurn() {
        FakeUnit knight = FakeUnit.hero("Knight", 10, 9, 10, 0);
        FakeUnit goblin = FakeUnit.enemy("Goblin", 1, 1, 50, 0).attacking();
        knight.addStatus(new OneTurnStatus());
        knight.acting((self, ctx) -> self.getStatuses().isEmpty()
                ? FakeUnit.action(self, "Finish", c -> c.dealDamage(self, goblin, DamageType.PHYSICAL, 1000))
                : FakeUnit.action(self, "Wait", c -> { }));

        assertEquals(BattleResult.WON, run(knight, goblin));
        assertTrue(events.stream().anyMatch(e -> e.type() == EventType.STATUS_EXPIRED));
    }

    /*
     * Round 1, in Dexterity order: the Knight freezes the Ogre, burns the Imp and knocks out the
     * Goblin. The frozen Ogre then skips its turn, the burning Imp takes its burn damage and still
     * acts, and the knocked-out Goblin gets no turn at all. In round 2 the Knight finishes the rest.
     */
    @Test
    void shouldHandleFrozenBurningAndKnockedOutUnitsWhenInTheSameRound() {
        FakeUnit knight = FakeUnit.hero("Knight", 50, 9, 10, 0);
        FakeUnit ogre = FakeUnit.enemy("Ogre", 1, 5, 20, 0).acting(BattleTest::waiting);
        FakeUnit imp = FakeUnit.enemy("Imp", 1, 4, 20, 0);
        FakeUnit goblin = FakeUnit.enemy("Goblin", 1, 3, 20, 0).acting(BattleTest::waiting);
        List<Integer> impHpOnItsTurn = new ArrayList<>();
        imp.acting((self, ctx) -> {
            impHpOnItsTurn.add(self.getCurrentHp());
            return waiting(self, ctx);
        });
        knight.acting((self, ctx) -> knight.getTurnsTaken() == 1
                ? freezeBurnAndKnockOut(self, ogre, imp, goblin)
                : finishAll(self));

        BattleResult result = battle.run(List.of(knight), List.of(ogre, imp, goblin), new Inventory());

        assertEquals(BattleResult.WON, result);
        assertEquals(List.of(knight, ogre, imp, knight), turnsStarted());
        assertEquals(0, ogre.getTurnsTaken());
        assertTrue(events.stream().anyMatch(e -> e.type() == EventType.TURN_STARTED
                && e.source() == ogre && e.message().contains("skips the turn")));
        int burnTick = (int) Math.round(imp.getMaxHp() * BurnStatus.HP_PERCENT_PER_STACK);
        assertEquals(List.of(imp.getMaxHp() - burnTick), impHpOnItsTurn);
        assertEquals(0, goblin.getTurnsTaken());
        assertTrue(goblin.getState().isKnockedOut());
    }

    private static BattleAction waiting(Unit self, BattleContext ctx) {
        return FakeUnit.action(self, "Wait", c -> { });
    }

    private static BattleAction freezeBurnAndKnockOut(Unit self, Unit frozen, Unit burning, Unit fallen) {
        return FakeUnit.action(self, "Freeze, burn and strike", c -> {
            new FreezeEffect(1).apply(self, frozen, c);
            new ApplyStatusEffect(StatusKind.BURN, 1, 3).apply(self, burning, c);
            c.dealDamage(self, fallen, DamageType.PHYSICAL, 1000);
        });
    }

    private static BattleAction finishAll(Unit self) {
        return FakeUnit.action(self, "Finish", c -> c.opponentsOf(self).stream()
                .filter(target -> !target.isKnockedOut())
                .forEach(target -> c.dealDamage(self, target, DamageType.PHYSICAL, 1000)));
    }

    /** Returns the unit of every TURN_STARTED event, in order. */
    private List<Unit> turnsStarted() {
        return events.stream().filter(e -> e.type() == EventType.TURN_STARTED).map(GameEvent::source).toList();
    }

    private BattleResult run(Unit hero, Unit enemy) {
        return battle.run(List.of(hero), List.of(enemy), new Inventory());
    }

    /** A state that never lets the unit act, standing in for Frozen. */
    private static class StuckState implements UnitState {
        @Override
        public String getName() {
            return "Stuck";
        }

        @Override
        public boolean canAct() {
            return false;
        }

        @Override
        public boolean isKnockedOut() {
            return false;
        }

        @Override
        public void onTurnEnd(Unit owner) {
        }
    }

    /** A Burn-like status that knocks its owner out at the start of its turn. */
    private static class LethalStatus extends OneTurnStatus {
        @Override
        public StatusKind getKind() {
            return StatusKind.BURN;
        }

        @Override
        public void onTurnStart(Unit owner, BattleContext ctx) {
            owner.takeDamage(owner.getCurrentHp());
        }
    }

    /** A status that runs out after one turn start. */
    private static class OneTurnStatus implements StatusEffect {
        private boolean expired;

        @Override
        public StatusKind getKind() {
            return StatusKind.SHIELD;
        }

        @Override
        public int modifyIncomingDamage(int damage, DamageType type) {
            return damage;
        }

        @Override
        public void onTurnStart(Unit owner, BattleContext ctx) {
            expired = true;
        }

        @Override
        public void stackWith(StatusEffect other) {
        }

        @Override
        public boolean isExpired() {
            return expired;
        }
    }

    /** Player input is never asked, because FakeUnit decides its own actions. */
    private static class NoInput implements PlayerInput {
        @Override
        public BattleAction chooseAction(Unit hero, BattleContext ctx) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Unit> chooseParty(List<Unit> roster, int size) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int chooseOption(String title, List<String> options) {
            throw new UnsupportedOperationException();
        }
    }
}
