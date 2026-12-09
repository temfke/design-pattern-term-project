package com.cse351.rpg.ai;

import com.cse351.rpg.combat.SimpleBattleContext;
import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.EnemyAI;
import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.Inventory;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.data.ItemContent;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import com.cse351.rpg.enemy.Enemy;
import com.cse351.rpg.hero.Hero;
import com.cse351.rpg.prototype.PrototypeRegistry;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the three enemy AI strategies. */
class EnemyAITest {

    private static final String CALM = "calm";

    private final PrototypeRegistry prototypes =
            new PrototypeRegistry(new UnitTypeRegistry(), new SkillCatalog(), ItemContent.createCatalog());
    private final Hero knight = prototypes.newHero("hero.knight");
    private final Hero cleric = prototypes.newHero("hero.cleric");

    private BattleContext against(Enemy enemy) {
        return new SimpleBattleContext(List.of(knight, cleric), List.of(enemy), new Inventory(), new EventBus());
    }

    /** A calm strategy that is easy to recognise. */
    private static EnemyAI calmMarker() {
        return (self, ctx) -> new BattleAction() {
            @Override
            public String getName() {
                return CALM;
            }

            @Override
            public Unit getUser() {
                return self;
            }

            @Override
            public void execute(BattleContext context) {
                // Does nothing.
            }
        };
    }

    @Test
    void shouldOnlyChooseLegalMovesWhenRandom() {
        Enemy goblin = prototypes.newEnemy("enemy.goblin", 1);
        knight.takeDamage(knight.getMaxHp());
        EnemyAI ai = new RandomAI(new Random(1));
        Set<String> seen = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            seen.add(ai.chooseAction(goblin, against(goblin)).getName());
        }

        assertEquals(Set.of("attacks Cleric", "uses skill Power Slash"), seen);
    }

    @Test
    void shouldOnlyAttackWhenNoSkillIsAffordable() {
        Enemy goblin = prototypes.newEnemy("enemy.goblin", 1);
        goblin.spendAp(goblin.getAp());

        BattleAction action = new RandomAI(new Random(1)).chooseAction(goblin, against(goblin));

        assertTrue(action.getName().startsWith("attacks"));
        assertSame(goblin, action.getUser());
    }

    @Test
    void shouldTargetLowestHpHeroWhenAggressive() {
        Enemy wolf = prototypes.newEnemy("enemy.wolf", 1);
        cleric.takeDamage(cleric.getMaxHp() - 20);
        int knightHp = knight.getCurrentHp();
        BattleContext ctx = against(wolf);

        BattleAction action = new AggressiveAI().chooseAction(wolf, ctx);
        action.execute(ctx);

        assertEquals("uses skill Bite", action.getName());
        assertTrue(cleric.getCurrentHp() < 20);
        assertEquals(knightHp, knight.getCurrentHp());
    }

    @Test
    void shouldUseCalmStrategyWhenBossIsAtHalfHpOrMore() {
        Enemy boss = prototypes.newEnemy("boss.level16", 1);
        boss.takeDamage(boss.getMaxHp() / 2);

        assertEquals(CALM, new BossAI(calmMarker()).chooseAction(boss, against(boss)).getName());
    }

    @Test
    void shouldUseMostExpensiveSkillWhenBossIsEnraged() {
        Enemy boss = prototypes.newEnemy("boss.level16", 1);
        boss.takeDamage(boss.getMaxHp() / 2 + 1);
        boss.gainAp(Enemy.MAX_AP);

        BattleAction action = new BossAI(calmMarker()).chooseAction(boss, against(boss));

        assertEquals("uses skill Cataclysm", action.getName());
    }

    @Test
    void shouldAttackWeakestHeroWhenEnragedBossCannotAffordASkill() {
        Enemy boss = prototypes.newEnemy("boss.level16", 1);
        boss.takeDamage(boss.getMaxHp() - 1);

        BattleAction action = new BossAI(calmMarker()).chooseAction(boss, against(boss));

        assertEquals("attacks Cleric", action.getName());
    }
}
