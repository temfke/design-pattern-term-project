package com.cse351.rpg.ui;

import com.cse351.rpg.core.EventType;
import com.cse351.rpg.core.GameEvent;
import com.cse351.rpg.core.GameEventListener;
import com.cse351.rpg.core.Unit;

/**
 * Prints the game to the console by listening to events on the EventBus.
 *
 * It shows the combat log, and at the start of each turn it also shows
 * the acting unit's HP and AP bars. It never changes the game state.
 * Pattern: Observer, role: ConcreteObserver.
 */
public class ConsoleView implements GameEventListener {
    // Number of characters in an HP or AP bar
    private static final int BAR_WIDTH = 10;
    private static final String BAR_FILLED = "#";
    private static final String BAR_EMPTY = "-";

    /**
     * Prints one event. Turn starts also show the unit's HP and AP.
     *
     * @param event the event that happened
     */
    @Override
    public void onEvent(GameEvent event) {
        String message = event.message() == null ? "" : event.message();
        Unit unit = event.source();
        if (event.type() == EventType.TURN_STARTED && unit != null) {
            System.out.println("\n--- " + message + " ---");
            printHpBar(unit);
            printApBar(unit);
        } else if (event.type() == EventType.BATTLE_STARTED
                || event.type() == EventType.BATTLE_WON
                || event.type() == EventType.BATTLE_LOST) {
            System.out.println("\n=== " + message + " ===");
        } else if (!message.isEmpty()) {
            System.out.println(message);
        }
    }

    // Prints the unit's HP as a bar, for example HP [#####-----] 25/50.
    // Any HP above 0 shows at least one filled cell.
    private void printHpBar(Unit unit) {
        int hp = Math.max(0, unit.getCurrentHp());
        int max = unit.getMaxHp();
        int filled = (hp == 0 || max <= 0) ? 0 : Math.max(1, Math.min(BAR_WIDTH, hp * BAR_WIDTH / max));
        System.out.println("HP [" + BAR_FILLED.repeat(filled) + BAR_EMPTY.repeat(BAR_WIDTH - filled)
                + "] " + hp + "/" + max);
    }

    // Prints the unit's AP as a bar, for example AP [###-------] 3/9.
    // Any AP above 0 shows at least one filled cell.
    private void printApBar(Unit unit) {
        int ap = Math.max(0, unit.getAp());
        int filled = ap == 0 ? 0 : Math.max(1, Math.min(BAR_WIDTH, ap * BAR_WIDTH / Unit.MAX_AP));
        System.out.println("AP [" + BAR_FILLED.repeat(filled) + BAR_EMPTY.repeat(BAR_WIDTH - filled)
                + "] " + ap + "/" + Unit.MAX_AP);
    }
}
