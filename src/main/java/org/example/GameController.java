package org.example;

import javafx.util.Pair;
import lombok.RequiredArgsConstructor;
import org.example.commands.*;

import java.util.Arrays;

@RequiredArgsConstructor
public class GameController {
    private final GameView view;
    private final ServerHandler server;

    private PawnColor myColor;
    private PawnColor[][] board;
    private boolean isMyTurn = false;
    private String gameId;
    private boolean gameStarted = false;

    public void start() {
        handleInit();

        handleGame();
    }

    /**
     * Handles the game initialization process, prompting the user to create or join a game.
     */
    private void handleInit() {
        String mode = view.promptForGameInit();
        if ("1".equals(mode)) {
            server.send(new CreateGameCommand());

        } else {
            String gameId = view.promptForGameId();
            server.send(new JoinGameCommand(gameId));
        }
    }


    /**
     * Handles messages received from the server. Should be called externally when a message is received.
     * @param message The message received from the server.
     */
    public void onMessageFromServer(Object message) {
        if (message instanceof GameStartedCommand command) {

            gameId = command.getGameId();
            this.myColor = command.getPlayerColor();
            view.displayMessage("Game started! You are playing as " + myColor + ". Game code is: " + gameId);

            // empty board init for now
            this.board = new PawnColor[command.getBoardSize()][command.getBoardSize()];

            if (command.isHasTwoPlayers()) {
                gameStarted = true;
                view.displayBoard(board);

                // todo change it to load turn from server. for now hardcoded
                if(myColor == PawnColor.BLACK) {
                    isMyTurn = true;
                    view.displayMessage("It's your turn!");
                } else {
                    isMyTurn = false;
                    view.displayMessage("Waiting for opponent's move...");
                }
            } else {
                view.displayMessage("Waiting for another player to join... Your game will start automatically soon.");
            }
        }
        else if (message instanceof UpdateBoardCommand command) {
            IO.println("Received board update from server.");
            IO.println(Arrays.deepToString(command.getBoard()));
            this.board = command.getBoard();
            view.displayBoard(this.board);
            isMyTurn = command.getCurrentTurn() == myColor;
        }
        else if (message instanceof ErrorMessageCommand command) {
            view.displayMessage(command.getMessage());
        } else {
            IO.println("Unknown message type received from server: " + message.getClass());
        }
    }

    /**
     * Handles the main game loop, prompting the player for moves and sending them to the server.
     */
    private void handleGame() {

        while(!gameStarted) {
            // wait for the game to start
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        while (true) {

            if(!isMyTurn) {
                // wait for opponent's move
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                continue;
            }

            // get player move from view
            Pair<Integer, Integer> coords = view.promptForMove();

            server.send(new MoveCommand(coords.getKey(), coords.getValue(), gameId));
            isMyTurn = false;
        }
    }
}
