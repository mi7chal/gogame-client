package org.example;

import javafx.util.Pair;

public class ConsoleView implements GameView {
    private final java.util.Scanner scanner = new java.util.Scanner(System.in);

    @Override
    public void displayBoard(PawnColor[][] board) {
        int size = board.length;

        // header
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) sb.append(String.format("%2d ", i));

        for (int i = 0; i < size; i++) {
            System.out.printf("%2d ", i);
            for (int j = 0; j < size; j++) {
                String symbol = switch (board[j][i]) {
                    case BLACK -> " X ";
                    case WHITE -> " O ";
                    case null -> " + ";
                };
                System.out.print(symbol);
            }
            System.out.println();
        }
    }

    @Override
    public void displayMessage(String message) {
        System.out.println("MESSAGE: " + message);
    }

    @Override
    public void displayErrorMessage(String message) {
        System.out.println("ERROR: " + message);
    }

    @Override
    public String promptForGameId() {
        System.out.println("Enter game ID:");
        return scanner.nextLine();
    }

    @Override
    public String promptForGameInit() {
        System.out.println("Select an option:");
        System.out.println("[1] Start New Game");
        System.out.println("[2] Join Existing Game");
        return scanner.nextLine();
    }

    @Override
    public Pair<Integer, Integer> promptForMove() {
        System.out.println("Enter your move (format: X Y):");

        while (true) {
            try {
                String[] parts = scanner.nextLine().split(" ");
                return new Pair<>(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter your move in the format: X Y");
            }
        }
    }
}
