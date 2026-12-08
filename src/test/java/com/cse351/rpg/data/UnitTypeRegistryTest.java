package com.cse351.rpg.data;

import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.UnitType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests the unit type flyweight factory and its content. */
class UnitTypeRegistryTest {

    private final UnitTypeRegistry types = new UnitTypeRegistry();
    private final SkillCatalog skills = new SkillCatalog();

    @Test
    void shouldReturnSameObjectWhenIdIsLookedUpTwice() {
        assertSame(types.get("enemy.goblin"), types.get("enemy.goblin"));
    }

    @Test
    void shouldHoldAllContentWhenCreated() {
        List<String> ids = types.getIds();

        assertEquals(5, ids.stream().filter(id -> id.startsWith("hero.")).count());
        assertEquals(8, ids.stream().filter(id -> id.startsWith("enemy.")).count());
        assertEquals(4, ids.stream().filter(id -> id.startsWith("boss.")).count());
    }

    @Test
    void shouldOnlyUseExistingSkillsWhenTypesAreRead() {
        for (String id : types.getIds()) {
            UnitType type = types.get(id);
            assertDoesNotThrow(() -> skills.getAll(type.getSkillIds()), id);
            for (DamageType damage : DamageType.values()) {
                assertNotNull(type.getAffinity(damage));
            }
        }
    }

    @Test
    void shouldRejectWhenIdIsUnknownOrRegisteredTwice() {
        assertThrows(IllegalArgumentException.class, () -> types.get("enemy.dragon"));
        assertThrows(IllegalArgumentException.class, () -> types.register(types.get("enemy.goblin")));
    }
}
