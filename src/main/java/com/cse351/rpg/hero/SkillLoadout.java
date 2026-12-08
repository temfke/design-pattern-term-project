package com.cse351.rpg.hero;

import java.util.ArrayList;
import java.util.List;

import com.cse351.rpg.core.Skill;

/**
 * The hero's Skills menu: a fixed number of slots, each holding one
 * unlocked skill or nothing.
 *
 * It does not check whether a skill is unlocked. Hero.equipSkill does
 * that through SkillTree before calling equip.
 */
public class SkillLoadout {
    // Number of slots in the Skills menu
    public static final int SLOT_COUNT = 3;

    // Skill in each slot; an empty slot is null
    private final Skill[] skills;

    /** Creates a loadout with all slots empty. */
    public SkillLoadout() {
        this.skills = new Skill[SLOT_COUNT];
    }

    /**
     * Puts a skill in a slot, replacing what was there.
     * Does nothing if the slot number is invalid, the skill is null,
     * or the same skill is already equipped.
     *
     * @param slot the slot index (0 to SLOT_COUNT - 1)
     * @param s    the skill to equip
     */
    public void equip(int slot, Skill s) {
        if (slot < 0 || slot >= SLOT_COUNT || s == null) {
            return;
        }
        for (Skill equipped : skills) {
            if (equipped != null && equipped.getId().equals(s.getId())) {
                return;
            }
        }
        skills[slot] = s;
    }

    /**
     * Empties a slot. Does nothing if the slot number is invalid.
     *
     * @param slot the slot index (0 to SLOT_COUNT - 1)
     */
    public void clear(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return;
        }
        skills[slot] = null;
    }

    /**
     * Returns the skill in a slot.
     *
     * @param slot the slot index (0 to SLOT_COUNT - 1)
     * @return the skill, or null if the slot is empty or the slot number is invalid
     */
    public Skill get(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return null;
        }
        return skills[slot];
    }

    /**
     * Returns the equipped skills, skipping empty slots.
     *
     * @return a new list, so changing it does not affect the loadout
     */
    public List<Skill> getEquipped() {
        List<Skill> list = new ArrayList<>();
        for (Skill skill : skills) {
            if (skill != null) {
                list.add(skill);
            }
        }
        return list;
    }
}
