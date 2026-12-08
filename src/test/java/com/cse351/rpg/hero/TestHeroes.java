package com.cse351.rpg.hero;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.TargetType;
import com.cse351.rpg.core.UnitType;
import com.cse351.rpg.item.Equipment;
import com.cse351.rpg.item.ItemCatalog;

/** Builds real heroes and skills for the hero tests. */
final class TestHeroes {
    static final Equipment IRON_RING = new Equipment("equip.iron_ring", "Iron Ring", Map.of(StatType.DEFENSE, 5));

    private TestHeroes() {
    }

    /** A level 1 Knight: Strength 20, Defense 10, Vitality 10, with the given skills all locked. */
    static Hero knight(Skill... skills) {
        UnitType type = new UnitType("hero.knight", "Knight",
                Map.of(StatType.STRENGTH, 20, StatType.DEFENSE, 10, StatType.VITALITY, 10),
                Map.of(StatType.STRENGTH, 2), Map.of(), List.of(), 0);
        Map<String, Skill> all = new LinkedHashMap<>();
        for (Skill skill : skills) {
            all.put(skill.getId(), skill);
        }
        return new Hero("Knight", type, 1, new ItemCatalog(Map.of(), Map.of(IRON_RING.getId(), IRON_RING), Map.of()),
                new SkillTree(all, Set.of()));
    }

    /** A skill with no effects. */
    static Skill skill(String id, int unlockCost, String... requires) {
        return new Skill(id, id, "", 1, TargetType.SELF, List.of(), unlockCost, List.of(requires));
    }
}
