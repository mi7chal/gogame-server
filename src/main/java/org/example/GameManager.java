package org.example;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class GameManager {
    @Getter
    private static final GameManager instance = new GameManager();
    private final Map<String, GoGame> games = new ConcurrentHashMap<>();
    private final AppConfig config = ConfigLoader.getInstance().load();


    /**
     * Creates a new Go game and assigns it a unique ID.
     * @param player1 the first player
     * @return game
     */
    public synchronized GoGame createGame(PlayerHandler player1) {
        assert player1 != null : "Player 1 must not be null";

        log.trace("Creating new game for player {}", player1.getPlayerAddress());

        GoGame game = new GoGame(config.getGame().getBoardSize(), config.getGame().getCodeLength());
        game.setPlayer1(player1);

        games.put(game.getId(), game);

        log.debug("New game with ID {} created for player {}, with board size {}", game.getId(), player1.getPlayerAddress(), config.getGame().getBoardSize());

        return game;
    }

    /**
     * Allows a second player to join an existing game.
     * @param gameId the unique game ID
     * @param player2 the second player
     * @return the GoGame instance
     * @throws IllegalArgumentException if the game ID does not exist
     * @throws IllegalStateException if the game is already full
     */
    public synchronized GoGame joinGame(String gameId, PlayerHandler player2) {
        assert gameId != null && !gameId.isEmpty() : "Game ID must not be null or empty";
        assert player2 != null : "Player 2 must not be null";

        log.trace("Player {} is attempting to join game with ID {}", player2.getPlayerAddress(), gameId);

        GoGame game = games.get(gameId);

        if (game == null) {
            log.debug("Game with ID {} not found for player {}. Join attempt failed.", gameId, player2.getPlayerAddress());

            throw new IllegalArgumentException("Game with ID " + gameId + " does not exist.");
        } else if (game.getPlayer2() != null) {
            log.debug("Game with ID {} is already full. Player {} cannot join.", gameId, player2.getPlayerAddress());

            throw new IllegalStateException("Game with ID " + gameId + " is already full.");
        }

        game.setPlayer2(player2);

        log.debug("Player {} successfully joined game with ID {}", player2.getPlayerAddress(), gameId);

        return game;
    }
}
