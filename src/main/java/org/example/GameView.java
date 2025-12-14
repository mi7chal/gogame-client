package org.example;


import javafx.util.Pair;

public interface GameView {
    void displayBoard(PawnColor[][] board);
    void displayMessage(String message);
    void displayErrorMessage(String message);
    String promptForGameId();
    String promptForGameInit();
    Pair<Integer, Integer> promptForMove();

}
