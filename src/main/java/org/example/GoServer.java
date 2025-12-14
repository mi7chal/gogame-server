package org.example;

import lombok.extern.slf4j.Slf4j;

import java.net.ServerSocket;
import java.net.Socket;

/**
 * Main server class for the Go game server.
 */
@Slf4j
public class GoServer {
    private AppConfig config;


    private void init() {
        log.trace("Initializing server...");
        config = ConfigLoader.getInstance().load();
        log.trace("Server config loaded.");
    }

    /**
     * Starts the Go game server.
     */
    public void start() {
        init();

        log.trace("Starting Go server...");
        try (ServerSocket serverSocket = new ServerSocket(config.getServer().getPort())) {
            log.info("Server started. Listening on port {}!", config.getServer().getPort());

            while (true) {
                Socket clientSocket = serverSocket.accept();
                handleClient(clientSocket);
            }

        } catch (Exception e) {
            log.error("Unexpected server error during startup: ", e);
        }
    }

    /**
     * Handles a new client connection.
     * @param socket client socket
     */
    private void handleClient(Socket socket) {
        log.debug("New client connected from {}", socket.getRemoteSocketAddress());
        PlayerHandler handler = new PlayerHandler(socket);
        new Thread(handler).start();
    }
}