package com.cse351.rpg.hero;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.cse351.rpg.core.BattleAction;
import com.cse351.rpg.core.BattleContext;
import com.cse351.rpg.core.BuffType;
import com.cse351.rpg.core.DamageType;
import com.cse351.rpg.core.HeroSnapshot;
import com.cse351.rpg.core.PlayerInput;
import com.cse351.rpg.core.Skill;
import com.cse351.rpg.core.StatSource;
import com.cse351.rpg.core.StatType;
import com.cse351.rpg.core.Unit;
import com.cse351.rpg.core.UnitType;
import com.cse351.rpg.item.Equipment;
import com.cse351.rpg.item.ItemCatalog;
import com.cse351.rpg.item.Weapon;
import com.cse351.rpg.stats.BaseStats;
import com.cse351.rpg.stats.BuffDecorator;
import com.cse351.rpg.stats.EquipmentDecorator;

/**
 * A playable hero: a Unit with XP, skill points, a skill tree, a 3-slot
 * Skills menu, a weapon and two equipment slots.
 *
 * Its stats are built as a Decorator chain: BaseStats, then one
 * EquipmentDecorator per equipped item, then one BuffDecorator per
 * active buff. Pattern: Decorator (builds the chain), Prototype
 * (copy), Memento (snapshot and restore).
 */
public class Hero extends Unit {
    /** Skill points gained on each level up. */
    public static final int POINTS_PER_LEVEL = 1;

    /** Number of ring/talisman slots. */
    public static final int EQUIPMENT_SLOTS = 2;

    // Used to find weapons and equipment by id when restoring a save
    private final ItemCatalog items;
    // Equipped rings and talismans; an empty slot is null
    private final Equipment[] equipment = new Equipment[EQUIPMENT_SLOTS];
    // The 3-slot Skills menu used in battle
    private final SkillLoadout loadout = new SkillLoadout();
    // Every skill the hero can learn and which ones are unlocked
    private SkillTree skillTree;
    // Equipped weapon, or null (then a normal attack uses Strength)
    private Weapon weapon;
    // XP gathered towards the next level
    private int xp;
    // Skill points not spent yet
    private int skillPoints;

    /**
     * Creates a hero. Stats are built on first use, not here.
     *
     * @param name      hero name
     * @param type      shared unit type (base stats, growth)
     * @param level     starting level
     * @param items     catalog used when restoring a save
     * @param skillTree every skill the hero can learn and which are unlocked
     */
    public Hero(String name, UnitType type, int level, ItemCatalog items, SkillTree skillTree) {
        super(name, type, level);
        this.items = items;
        this.skillTree = skillTree;
    }

    // Copy constructor used by copy() (Prototype). HP, AP, state, statuses
    // and buffs start fresh (see Unit); everything else is copied.
    private Hero(Hero other) {
        super(other);
        this.items = other.items;
        this.weapon = other.weapon;
        this.xp = other.xp;
        this.skillPoints = other.skillPoints;
        System.arraycopy(other.equipment, 0, equipment, 0, EQUIPMENT_SLOTS);
        // The copy gets its own tree, so unlocking on it does not change the original
        Map<String, Skill> all = new LinkedHashMap<>();
        for (Skill s : other.skillTree.getAll()) {
            all.put(s.getId(), s);
        }
        this.skillTree = new SkillTree(all, unlockedIds(other.skillTree));
        // Each skill keeps its slot, so an empty slot stays empty
        for (int slot = 0; slot < SkillLoadout.SLOT_COUNT; slot++) {
            loadout.equip(slot, other.loadout.get(slot));
        }
    }

    /**
     * Adds XP and levels up as many times as the XP allows.
     * Leftover XP is kept.
     *
     * @param amount XP gained (ignored if 0 or less)
     * @return the number of levels gained (0 if none), so the caller
     *         (ExperienceSystem) can publish XP_GAINED and LEVEL_UP
     */
    public int gainXp(int amount) {
        if (amount <= 0) {
            return 0;
        }
        xp += amount;
        int levelsGained = 0;
        while (getLevel() < LevelCurve.MAX_LEVEL
                && xp >= LevelCurve.xpToNext(getLevel())) {
            // Spend the XP for this level; the rest carries over
            xp -= LevelCurve.xpToNext(getLevel());
            levelUp();
            levelsGained++;
        }
        return levelsGained;
    }

    // Raises the level by one (setLevel rebuilds the stats) and awards skill points
    private void levelUp() {
        setLevel(getLevel() + 1);
        skillPoints += POINTS_PER_LEVEL;
    }

    /** Returns the hero's current XP towards the next level. */
    public int getXp() {
        return xp;
    }

    /** Returns the unspent skill points. */
    public int getSkillPoints() {
        return skillPoints;
    }

    /**
     * Unlocks a skill and spends its cost from the skill points.
     * The skill must exist, be locked, be affordable and have all its
     * required skills unlocked (checked by SkillTree.canUnlock).
     *
     * @param skillId the skill's id
     * @return true if unlocked, false if not allowed
     */
    public boolean unlockSkill(String skillId) {
        if (!skillTree.canUnlock(skillId, skillPoints)) {
            return false;
        }
        Skill skill = skillTree.unlock(skillId);
        skillPoints -= skill.getUnlockCost();
        return true;
    }

    /**
     * Puts an unlocked skill in a Skills menu slot.
     *
     * @param slot    slot index (0 to SLOT_COUNT - 1)
     * @param skillId the skill's id
     * @return true if equipped, false if locked, invalid or already equipped
     */
    public boolean equipSkill(int slot, String skillId) {
        if (slot < 0 || slot >= SkillLoadout.SLOT_COUNT
                || !skillTree.isUnlocked(skillId)) {
            return false;
        }
        // A skill can be in only one slot
        for (Skill equipped : loadout.getEquipped()) {
            if (equipped.getId().equals(skillId)) {
                return false;
            }
        }
        // Find the skill object in the tree
        Skill s = null;
        for (Skill i : skillTree.getAll()) {
            if (i.getId().equals(skillId)) {
                s = i;
            }
        }
        if (s == null) {
            return false;
        }
        loadout.equip(slot, s);
        return true;
    }

    /**
     * Empties a Skills menu slot. Does nothing if the slot number is invalid.
     *
     * @param slot slot index (0 to SLOT_COUNT - 1)
     */
    public void unequipSkill(int slot) {
        loadout.clear(slot);
    }

    /**
     * Returns the skill in a Skills menu slot (used by SkillTreeScreen).
     *
     * @param slot slot index (0 to SLOT_COUNT - 1)
     * @return the skill, or null if the slot is empty or invalid
     */
    public Skill getSkillInSlot(int slot) {
        return loadout.get(slot);
    }

    /**
     * Equips a weapon and rebuilds the stats.
     *
     * @param weapon the weapon to equip, or null to unequip
     */
    public void equipWeapon(Weapon weapon) {
        this.weapon = weapon;
        refreshStats();
    }

    /**
     * Equips a ring or talisman and rebuilds the stats.
     *
     * @param slot      slot index (0 or 1)
     * @param equipment the item to equip, or null to empty the slot
     */
    public void equipItem(int slot, Equipment equipment) {
        if (slot < 0 || slot >= EQUIPMENT_SLOTS) {
            return;
        }
        this.equipment[slot] = equipment;
        refreshStats();
    }

    /**
     * Returns the equipped weapon (used by EquipmentScreen).
     *
     * @return the weapon, or null if none is equipped
     */
    public Weapon getWeapon() {
        return weapon;
    }

    /**
     * Returns the ring or talisman in a slot (used by EquipmentScreen).
     *
     * @param slot slot index (0 to EQUIPMENT_SLOTS - 1)
     * @return the item, or null if the slot is empty or invalid
     */
    public Equipment getEquipment(int slot) {
        if (slot < 0 || slot >= EQUIPMENT_SLOTS) {
            return null;
        }
        return equipment[slot];
    }

    /** Returns the skill tree (used by SkillTreeScreen). */
    public SkillTree getSkillTree() {
        return skillTree;
    }

    /** Returns the skills in the Skills menu (equipped skills only). */
    @Override
    public List<Skill> getSkills() {
        return loadout.getEquipped();
    }

    /**
     * Returns the damage of a normal attack: the weapon's damage, or
     * plain Strength if no weapon is equipped. The damage type is not
     * used, because only physical attacks use the weapon.
     */
    @Override
    public int getAttackPower(DamageType type) {
        StatSource stats = getStats();
        if (weapon == null) {
            return stats.get(StatType.STRENGTH);
        }
        return weapon.computeDamage(stats);
    }

    /** Asks the player what to do this turn. */
    @Override
    public BattleAction decideAction(BattleContext ctx, PlayerInput input) {
        return input.chooseAction(this, ctx);
    }

    /**
     * Builds the stat chain: base stats, then equipment, then buffs.
     * Rebuilding drops removed items and expired buffs.
     */
    @Override
    protected StatSource buildStats() {
        StatSource stats = new BaseStats(getType().statsAt(getLevel()));
        for (Equipment piece : equipment) {
            if (piece != null) {
                stats = new EquipmentDecorator(piece, stats);
            }
        }
        for (BuffType buff : getBuffs().keySet()) {
            stats = new BuffDecorator(buff, stats);
        }
        return stats;
    }

    /**
     * Saves this hero's progress (Memento). HP, AP, statuses and buffs
     * are not saved, because they only matter inside a battle.
     *
     * @return the saved state of this hero
     */
    public HeroSnapshot snapshot() {
        // One entry per slot (null for an empty slot) so items keep their slot
        List<String> equipmentIds = new ArrayList<>();
        for (Equipment piece : equipment) {
            equipmentIds.add(piece == null ? null : piece.getId());
        }
        // Skills menu, one entry per slot (null for an empty slot) so skills keep their slot
        List<String> loadoutIds = new ArrayList<>();
        for (int slot = 0; slot < SkillLoadout.SLOT_COUNT; slot++) {
            Skill skill = loadout.get(slot);
            loadoutIds.add(skill == null ? null : skill.getId());
        }
        return new HeroSnapshot(getType().getId(), getLevel(), xp, skillPoints,
                weapon == null ? null : weapon.getId(), equipmentIds,
                new ArrayList<>(unlockedIds(skillTree)), loadoutIds);
    }

    /**
     * Restores this hero from a saved snapshot (Memento).
     *
     * @param snap the saved state made by snapshot()
     */
    public void restore(HeroSnapshot snap) {
        xp = snap.xp();
        skillPoints = snap.skillPoints();

        // Weapon and equipment are looked up by id in the item catalog
        weapon = snap.weaponId() == null ? null : items.weapon(snap.weaponId());
        Arrays.fill(equipment, null);
        for (int i = 0; i < snap.equipmentIds().size() && i < EQUIPMENT_SLOTS; i++) {
            String id = snap.equipmentIds().get(i);
            equipment[i] = id == null ? null : items.equipment(id);
        }

        // Same skills as before, with the saved ones unlocked
        List<Skill> all = skillTree.getAll();
        Map<String, Skill> allSkills = new LinkedHashMap<>();
        for (Skill i : all) {
            allSkills.put(i.getId(), i);
        }
        skillTree = new SkillTree(allSkills, new LinkedHashSet<>(snap.unlockedSkillIds()));

        // Empty the Skills menu, then put each saved skill back in its slot
        // (null marks an empty slot; unknown or locked ids are skipped)
        for (int slot = 0; slot < SkillLoadout.SLOT_COUNT; slot++) {
            loadout.clear(slot);
        }
        List<String> savedIds = snap.loadoutSkillIds();
        for (int slot = 0; slot < savedIds.size() && slot < SkillLoadout.SLOT_COUNT; slot++) {
            String id = savedIds.get(slot);
            Skill skill = id == null ? null : allSkills.get(id);
            if (skill != null && skillTree.isUnlocked(id)) {
                loadout.equip(slot, skill);
            }
        }

        // setLevel rebuilds the stats, so the new equipment is applied too
        setLevel(snap.level());
    }

    /** Returns a copy of this hero (Prototype). */
    @Override
    public Hero copy() {
        return new Hero(this);
    }

    // Collects the ids of a tree's unlocked skills
    private static Set<String> unlockedIds(SkillTree tree) {
        Set<String> ids = new LinkedHashSet<>();
        for (Skill skill : tree.getUnlocked()) {
            ids.add(skill.getId());
        }
        return ids;
    }
}
