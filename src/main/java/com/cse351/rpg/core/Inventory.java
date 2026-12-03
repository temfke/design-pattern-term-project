package com.cse351.rpg.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The party's shared consumables, counted by item id, for example item.potion x 3. */
public class Inventory {

    private final Map<String, Integer> counts = new LinkedHashMap<>();

    /** Adds n of the item. Does nothing when n is 0 or less. */
    public void add(String itemId, int n) {
        if (n > 0) {
            counts.merge(itemId, n, Integer::sum);
        }
    }

    /** Takes one of the item. Returns false and changes nothing if there is none left. */
    public boolean consume(String itemId) {
        int count = count(itemId);
        if (count <= 0) {
            return false;
        }
        if (count == 1) {
            counts.remove(itemId);
        } else {
            counts.put(itemId, count - 1);
        }
        return true;
    }

    /** Returns how many of the item are left, 0 if none. */
    public int count(String itemId) {
        return counts.getOrDefault(itemId, 0);
    }

    /** Returns every item id with its count, read-only, in the order they were first added. */
    public Map<String, Integer> getCounts() {
        return Collections.unmodifiableMap(counts);
    }
}
