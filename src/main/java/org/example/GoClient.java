package org.example;

/**
 * Main class for the Go game client.
 */
public class GoClient {
    // hardcoded for now todo: make configurable
    private static String HOST = "localhost";
    private static int PORT = 8123;

    /**
     * Starts the Go game client.
     */
    public void start() {
        try {
            GameView view = new ConsoleView();
            ServerHandler connection = new ServerHandler();
            GameController controller = new GameController(view, connection);

            connection.connect(HOST, PORT, controller::onMessageFromServer);

            controller.start();

        } catch (Exception e) {
            IO.println("Error while starting client: " + e.getMessage());
        }
    }

}
