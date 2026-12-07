package com.cse351.rpg.save;

import com.cse351.rpg.core.HeroSnapshot;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An unchangeable picture of the player's progress between two levels. Only GameProgress creates
 * one, and SaveManager stores it without looking inside.
 * Pattern: Memento, role: Memento.
 */
public class GameSave implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int levelNumber;
    private final ArrayList<HeroSnapshot> roster;
    private final ArrayList<String> ownedItemIds;
    private final LinkedHashMap<String, Integer> inventory;

    GameSave(int levelNumber, List<HeroSnapshot> roster, List<String> ownedItemIds, Map<String, Integer> inventory) {
        this.levelNumber = levelNumber;
        this.roster = new ArrayList<>(roster);
        this.ownedItemIds = new ArrayList<>(ownedItemIds);
        this.inventory = new LinkedHashMap<>(inventory);
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public List<HeroSnapshot> getRoster() {
        return Collections.unmodifiableList(roster);
    }

    public List<String> getOwnedItemIds() {
        return Collections.unmodifiableList(ownedItemIds);
    }

    public Map<String, Integer> getInventory() {
        return Collections.unmodifiableMap(inventory);
    }
}
