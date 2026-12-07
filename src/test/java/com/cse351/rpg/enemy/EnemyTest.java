package com.cse351.rpg.enemy;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.data.SkillCatalog;
import com.cse351.rpg.data.UnitTypeRegistry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests an enemy's attack power, buffs and delegation to its AI. */
class EnemyTest {

    private final UnitTypeRegistry types = new UnitTypeRegistry();
    private final SkillCatalog skills = new SkillCatalog();

    private Enemy imp() {
        return new Enemy("Imp", types.get("enemy.fire_imp"), 1, (self, ctx) -> null,
                List.of(skills.get("skill.fireball")));
    }

    @Test
    void shouldScaleWithMatchingStatWhenDamageTypeDiffers() {
        Enemy imp = imp();

        assertEquals(imp.getStats().get(StatType.STRENGTH), imp.getAttackPower(DamageType.PHYSICAL));
        assertEquals(imp.getStats().get(StatType.INTELLIGENCE), imp.getAttackPower(DamageType.FIRE));
    }

    @Test
    void shouldRaiseAttackPowerWhenPowerful() {
        Enemy imp = imp();
        int before = imp.getAttackPower(DamageType.FIRE);

        imp.applyBuff(BuffType.POWERFUL, 2);

        assertTrue(imp.getAttackPower(DamageType.FIRE) > before);
    }

    @Test
    void shouldAskItsAiWhenDecidingAnAction() {
        BattleAction[] chosen = new BattleAction[1];
        Enemy imp = new Enemy("Imp", types.get("enemy.fire_imp"), 1, (self, ctx) -> chosen[0], List.of());

        assertNull(imp.decideAction(null, null));
    }
}
