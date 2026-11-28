package com.cse351.rpg.core;

import java.util.List;

/** Asks the player to make choices during battles and between levels. */
public interface PlayerInput {

    /** Asks the player which action the hero uses and on whom. */
    ActionChoice chooseAction(Unit hero, BattleContext ctx);

    /** Asks the player to pick the party for the next level from the roster. */
    List<Unit> chooseParty(List<Unit> roster, int size);

    /** Shows a titled menu and returns the index of the chosen option. */
    int chooseOption(String title, List<String> options);
}
