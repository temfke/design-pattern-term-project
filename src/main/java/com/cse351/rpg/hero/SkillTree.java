package com.cse351.rpg.hero;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.cse351.rpg.core.Skill;

/**
 * Tracks which skills exist in a hero's skill tree and which are unlocked.
 *
 * It only checks and records unlocks. Spending skill points is done by
 * Hero.unlockSkill, which calls canUnlock, subtracts the cost and then
 * calls unlock.
 */
public class SkillTree {
    // All skills in the tree, keyed by id (insertion order is kept)
    private final Map<String, Skill> skills;
    // Ids of the skills the hero has unlocked (insertion order is kept)
    private final Set<String> unlocked;

    /**
     * Creates a skill tree.
     * Both collections are copied, so later changes to the caller's
     * collections do not affect this object.
     *
     * @param skills   all skills in the tree, keyed by id
     * @param unlocked ids of the skills that are already unlocked
     */
    public SkillTree(Map<String, Skill> skills, Set<String> unlocked) {
        this.skills = new LinkedHashMap<>(skills);
        this.unlocked = new LinkedHashSet<>(unlocked);
    }

    /**
     * Checks whether a skill is unlocked.
     *
     * @param id the skill's id
     * @return true if the skill is unlocked
     */
    public boolean isUnlocked(String id) {
        return unlocked.contains(id);
    }

    /**
     * Checks whether a skill can be unlocked with the given skill points.
     * The skill must exist, not be unlocked yet, cost no more than the
     * points available, and have all its required skills unlocked.
     *
     * @param id     the skill's id
     * @param points the hero's available skill points
     * @return true if the skill can be unlocked now
     */
    public boolean canUnlock(String id, int points) {
        Skill skill = skills.get(id);
        if (skill == null || unlocked.contains(id)) {
            return false;
        }
        if (points < skill.getUnlockCost()) {
            return false;
        }
        for (String requiredId : skill.getRequires()) {
            if (!unlocked.contains(requiredId)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Marks a skill as unlocked. Already unlocked skills stay unlocked.
     * This does not check or spend skill points.
     *
     * @param id the skill's id
     * @return the unlocked skill, or null if the id is unknown
     */
    public Skill unlock(String id) {
        Skill skill = skills.get(id);
        if (skill != null) {
            unlocked.add(id);
        }
        return skill;
    }

    /**
     * Returns the unlocked skills.
     *
     * @return a copy of the list of unlocked skills
     */
    public List<Skill> getUnlocked() {
        List<Skill> result = new ArrayList<>();
        for (String id : unlocked) {
            Skill skill = skills.get(id);
            if (skill != null) {
                result.add(skill);
            }
        }
        return result;
    }

    /**
     * Returns every skill in the tree, locked or unlocked.
     *
     * @return a copy of the list of all skills
     */
    public List<Skill> getAll() {
        return List.copyOf(skills.values());
    }
}
