package org.example;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.function.Consumer;

public class ServerHandler {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private volatile boolean running = true;

    private Consumer<Object> onMessageReceived;

    /**
     * Connects to the server at the specified host and port.
     * @param host the server host
     * @param port the server port
     * @param onMessageReceived callback for handling received messages
     * @throws IOException if an I/O error occurs when creating the socket
     */
    public void connect(String host, int port, Consumer<Object> onMessageReceived) throws IOException {
        this.onMessageReceived = onMessageReceived;
        this.socket = new Socket(host, port);
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.in = new ObjectInputStream(socket.getInputStream());

        // start listening thread
        new Thread(this::listen).start();
    }

    /**
     * Listens for incoming messages from the server.
     */
    private void listen() {
        try {
            while (running) {
                Object obj = in.readObject();

                if (onMessageReceived != null) {
                    onMessageReceived.accept(obj);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            // error ignoring for now due to console interface
        }
    }

    /**
     * Sends a command to the server.
     * @param command the command object to send
     */
    public void send(Object command) {
        try {
            out.writeObject(command);
            out.flush();
        } catch (IOException e) {
            // error ignoring for now due to console interface
        }
    }
}
