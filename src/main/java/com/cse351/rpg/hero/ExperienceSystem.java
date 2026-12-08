package com.cse351.rpg.hero;

import java.util.List;

import com.cse351.rpg.core.EventBus;
import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.GameEventListener;

/**
 * Gives the XP of every defeated enemy to each living hero of the party.
 *
 * It listens for UNIT_KNOCKED_OUT. A knocked-out unit that is not a Hero
 * and has an XP reward (the event's amount) counts as a defeated enemy.
 * Hero.gainXp only adds the XP and returns the levels gained; this class
 * publishes XP_GAINED and LEVEL_UP, because Hero has no EventBus.
 * Pattern: Observer, role: ConcreteObserver.
 */
public class ExperienceSystem implements GameEventListener {
    // Used to publish XP_GAINED and LEVEL_UP
    private final EventBus eventBus;
    // Heroes who earn XP in the current battle
    private List<Hero> party = List.of();

    /**
     * Creates the experience system. The caller subscribes it to the bus.
     *
     * @param eventBus the bus the XP and level up events are published on
     */
    public ExperienceSystem(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    /**
     * Sets the heroes who earn XP in the next battle.
     *
     * @param party the heroes in the battle (the list is copied)
     */
    public void setParty(List<Hero> party) {
        this.party = List.copyOf(party);
    }

    /**
     * Gives XP to every living hero when an enemy is knocked out.
     * Every other event is ignored.
     *
     * @param event the published event
     */
    @Override
    public void onEvent(GameEvent event) {
        boolean enemyFell = event.type() == EventType.UNIT_KNOCKED_OUT
                && !(event.source() instanceof Hero) && event.amount() > 0;
        if (!enemyFell) {
            return;
        }
        for (Hero hero : party) {
            if (!hero.isKnockedOut()) {
                reward(hero, event.amount());
            }
        }
    }

    // Gives the XP to one hero and publishes XP_GAINED, then LEVEL_UP if it levelled up
    private void reward(Hero hero, int xp) {
        int levelsGained = hero.gainXp(xp);
        eventBus.publish(new GameEvent(EventType.XP_GAINED,
                hero.getName() + " gains " + xp + " XP.", hero, xp));
        if (levelsGained > 0) {
            eventBus.publish(new GameEvent(EventType.LEVEL_UP,
                    hero.getName() + " reaches level " + hero.getLevel() + "!", hero, levelsGained));
        }
    }
}
