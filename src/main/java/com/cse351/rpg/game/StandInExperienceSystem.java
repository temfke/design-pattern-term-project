package com.cse351.rpg.game;

import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.GameEventListener;
import com.cse351.rpg.enemy.Enemy;
import com.cse351.rpg.hero.Hero;

import java.util.List;

/**
 * Gives the XP of every defeated enemy to each living hero of the party. It stands in for Member
 * 2's hero.ExperienceSystem, which is not written yet; delete it once that class exists.
 * Pattern: Observer, role: ConcreteObserver.
 */
class StandInExperienceSystem implements GameEventListener {

    private final EventBus eventBus;
    private List<Hero> party = List.of();

    StandInExperienceSystem(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    /** Sets the heroes who earn XP in the next battle. */
    void setParty(List<Hero> party) {
        this.party = List.copyOf(party);
    }

    @Override
    public void onEvent(GameEvent event) {
        if (event.type() != EventType.UNIT_KNOCKED_OUT || !(event.source() instanceof Enemy)) {
            return;
        }
        party.stream().filter(hero -> !hero.isKnockedOut()).forEach(hero -> reward(hero, event.amount()));
    }

    private void reward(Hero hero, int xp) {
        int levelsGained = hero.gainXp(xp);
        publish(EventType.XP_GAINED, hero.getName() + " gains " + xp + " XP.", hero, xp);
        if (levelsGained > 0) {
            publish(EventType.LEVEL_UP, hero.getName() + " reaches level " + hero.getLevel() + "!",
                    hero, levelsGained);
        }
    }

    private void publish(EventType type, String message, Hero hero, int amount) {
        eventBus.publish(new GameEvent(type, message, hero, amount));
    }
}
