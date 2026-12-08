package com.cse351.rpg;

import com.cse351.rpg.game.Game;

/** Entry point of the game. It only creates Game and calls start(). */
public class Main {

    public static void main(String[] args) {
        new Game().start();
    }
}
