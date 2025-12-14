package org.example;

import lombok.Data;

@Data
public class AppConfig {
    private ServerConfig server;
    private GameConfig game;

    @Data
    public static class ServerConfig {
        private int port;
        private String host;
    }

    @Data
    public static class GameConfig {
        private int boardSize;
        private double komi;
        private int codeLength;
    }
}