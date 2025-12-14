package org.example;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.example.commands.MoveCommand;

@Slf4j
public class GoGame {
    @Getter
    private final PawnColor[][] board;
    @Getter
    private final String id;

    @Getter
    private PlayerHandler player1;
    @Getter
    private PlayerHandler player2;

    @Getter
    private PawnColor currentTurn = PawnColor.BLACK; // black starts


    public GoGame(int boardSize, int idLength) {
        assert boardSize == 9 || boardSize == 19 || boardSize == 13: "Board size must be 9, 13, or 19";
        this.board = new PawnColor[boardSize][boardSize];

        this.id = StringUtils.generateRandomNumericString(idLength);
    }

    public void checkForGameStart() {
        log.trace("Checking for game start in game {}", this.getId());

        if(hasTwoPlayers()) {
            log.trace("Game {} has two players. Notifying players about game start.", this.getId());

            player1.notifyAboutGameReady();
            player2.notifyAboutGameReady();

            log.debug("Game {} has started with two players: {} and {}. Info sent", this.getId(), player1.getPlayerAddress(), player2.getPlayerAddress());
        } else {
            log.trace("Game {} does not have two players yet. Current players: {} and {}", this.getId(),
                    player1 != null ? player1.getPlayerAddress() : "null",
                    player2 != null ? player2.getPlayerAddress() : "null");
        }
    }

    public synchronized void setPlayer1(PlayerHandler player1) {
        assert player1 != null : "Player1 cannot be null";

        if(player1 == this.player2) {
            log.warn("Attempted to set Player1 to the same instance as Player2 in game {}", this.getId());
            throw new IllegalArgumentException("Player1 cannot be the same as Player2");
        }

        this.player1 = player1;

        log.trace("Player1 in game {} set: {}", this.getId(), player1.getPlayerAddress());
    }

    public synchronized void setPlayer2(PlayerHandler player2) {
        assert player2 != null : "Player2 cannot be null";

        if(player2 == this.player1) {
            log.warn("Attempted to set Player2 to the same instance as Player1 in game {}", this.getId());
            throw new IllegalArgumentException("Player2 cannot be the same as Player1");
        }

        this.player2 = player2;

        log.trace("Player2 in game {} set: {}", this.getId(), player2.getPlayerAddress());
    }

    public boolean hasTwoPlayers() {
        return player1 != null && player2 != null;
    }

    public int getBoardSize() {
        return board.length;
    }

    /** Determines the color of the given player.
     * @param player the player whose color is to be determined
     * @return the color of the player
     * @throws IllegalArgumentException if the player is not part of this game
     */
    public synchronized PawnColor getPlayerColor(PlayerHandler player) {
        // for now player1 is always black. May change in future.

        if (player.equals(player1)) {
            return PawnColor.BLACK;
        } else if (player.equals(player2)) {
            return PawnColor.WHITE;
        } else {
            throw new IllegalArgumentException("Player is not part of this game.");
        }
    }

    public synchronized void processMove(PlayerHandler player, MoveCommand moveCommand) {
        assert moveCommand != null : "MoveCommand cannot be null";

        log.trace("Processing move from player {}: {}", player.getPlayerAddress(), moveCommand);

        if(player1 == null || player2 == null) {
            // todo throwing here
            return;
        }

        if(this.getPlayerColor(player) != currentTurn) {
            log.warn("It's not player {}'s turn in game {}", player.getPlayerAddress(), this.getId());
            // todo maybe throwing here
            return;
        }

        if(moveCommand.getX() < 0 || moveCommand.getX() >= board.length ||
           moveCommand.getY() < 0 || moveCommand.getY() >= board.length) {
            log.warn("Player {} attempted to make an out-of-bounds move in game {}: {}", player.getPlayerAddress(), this.getId(), moveCommand);
            // todo maybe throwing here
            return;
        }

        if(board[moveCommand.getX()][moveCommand.getY()] != null) {
            log.warn("Player {} attempted to place a stone on an occupied position in game {}: {}", player.getPlayerAddress(), this.getId(), moveCommand);
            // todo maybe throwing here
            return;
        }

        board[moveCommand.getX()][moveCommand.getY()] = this.getPlayerColor(player);
        log.trace("Successfully placed stone for player {} at position ({}, {}) in game {}", player.getPlayerAddress(), moveCommand.getX(), moveCommand.getY(), this.getId());

        currentTurn = currentTurn == PawnColor.BLACK ? PawnColor.WHITE : PawnColor.BLACK;

        player1.updateBoard();
        player2.updateBoard();

        log.trace("Board updated for both players in game {}", this.getId());

        log.debug("Player {} successfully made a move in game {}: {}", player.getPlayerAddress(), this.getId(), moveCommand);
    }

}
