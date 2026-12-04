package com.cse351.rpg.combat;

import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.TurnOrderStrategy;
import com.cse351.rpg.core.Unit;

import java.util.Comparator;
import java.util.List;

/**
 * Orders the units of a round by Dexterity, highest first. Ties go to heroes before enemies,
 * then alphabetically by name.
 * Pattern: Strategy, role: ConcreteStrategy.
 */
public class DexterityTurnOrder implements TurnOrderStrategy {

    /** Every hero's UnitType id starts with this prefix, for example hero.knight. */
    public static final String HERO_ID_PREFIX = "hero.";

    private static final Comparator<Unit> ORDER = Comparator
            .comparingInt(DexterityTurnOrder::dexterityOf).reversed()
            .thenComparing(unit -> isHero(unit) ? 0 : 1)
            .thenComparing(Unit::getName);

    /** Returns a new list with the units in the order they act. The given list is not changed. */
    @Override
    public List<Unit> order(List<Unit> units) {
        return units.stream().sorted(ORDER).toList();
    }

    private static int dexterityOf(Unit unit) {
        return unit.getStats().get(StatType.DEXTERITY);
    }

    private static boolean isHero(Unit unit) {
        String typeId = unit.getType().getId();
        return typeId != null && typeId.startsWith(HERO_ID_PREFIX);
    }
}
