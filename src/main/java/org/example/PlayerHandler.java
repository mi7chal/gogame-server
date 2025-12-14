package org.example;

import lombok.extern.slf4j.Slf4j;
import org.example.commands.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

@Slf4j
public class PlayerHandler implements Runnable{
    private final Socket socket;
    private PawnColor playerColor;
    private GoGame game;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public PlayerHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            try {
                handleGameInit();
            } catch(Exception e) {
                log.error("Game initialization error for player {}: {}", playerColor, e.getMessage());
                closeConnection();
                return;
            }

            handleGame();

        } catch (Exception e) {
            log.error("Player {} disconnected unexpectedly: {}", playerColor, e.getMessage());
        } finally {
            closeConnection();
        }
    }



    public String getPlayerAddress() {
        return socket.getRemoteSocketAddress().toString();
    }

    /** Handles the game initialization phase, including creating or joining a game.
     *
     * @throws IOException if an I/O error occurs while reading from or writing to the socket
     * @throws ClassNotFoundException if the class of a serialized object cannot be found
     */
    private void handleGameInit() throws IOException, ClassNotFoundException {
        while (game == null) {
            // todo add aditional try-catch here to handle invalid messages from client and don't close the connection right away
            Object message = in.readObject();

            if (message instanceof CreateGameCommand) {
                log.trace("Received {} from client {}", CreateGameCommand.class.getName(), this.getPlayerAddress());

                game = GameManager.getInstance().createGame(this);
                sendMessage(new GameStartedCommand(game.getId(), game.getBoardSize(), game.getPlayerColor(this), false));

                log.trace("Successfully created new game and sent {} to client {}", GameStartedCommand.class.getName(), this.getPlayerAddress());

                // todo consider waiting for another player to join the game here
                return;
            } else if(message instanceof JoinGameCommand joinGameCommand) {
                log.trace("Received {} from client {}", JoinGameCommand.class.getName(), this.getPlayerAddress());

                game = GameManager.getInstance().joinGame(joinGameCommand.getId(), this);
                if (game == null) {
                    log.warn("Client {} tried to join non-existing game with id {}", this.getPlayerAddress(), joinGameCommand.getId());

                    sendMessage(new ErrorMessageCommand("Game with id " + joinGameCommand.getId() + " does not exist."));

                    continue;
                }

                sendMessage(new GameStartedCommand(game.getId(), game.getBoardSize(), game.getPlayerColor(this), true));
                game.getPlayer2().notifyAboutGameReady();

                log.trace("Successfully joined existing game and sent {} to client {}", GameStartedCommand.class.getName(), this.getPlayerAddress());

                return;
            }

        }
    }

    private void handleGame() throws IOException, ClassNotFoundException {
        log.trace("Handling game {} for player {}", game.getId(), this.getPlayerAddress());

        while(true) {
            // todo consider try-catch here
            Object message = in.readObject();

            if(message instanceof MoveCommand moveCommand) {
                log.trace("Received {} from client {}", MoveCommand.class.getName(), this.getPlayerAddress());

                game.processMove(this, moveCommand);
            }  else {
                log.warn("Received unknown message type from client {}: {}", this.getPlayerAddress(), message.getClass().getName());
            }
        }
    }

    public void notifyAboutGameReady() {
        sendMessage(new GameStartedCommand(game.getId(), game.getBoardSize(), game.getPlayerColor(this), true));
    }

    public void updateBoard() {
        sendMessage(new UpdateBoardCommand(game.getBoard(), game.getCurrentTurn()));
    }

    private void sendMessage(Object message) {
        try {
            out.writeObject(message);
            out.flush();
            log.trace("Sent message to client {}: {}", this.getPlayerAddress(), message);
        } catch (IOException e) {
            log.error("Messsage sending error for client {}: {}", this.getPlayerAddress(), e.getMessage());
        }
    }

    private void closeConnection() {
        log.trace("Closing connection for client {}", this.getPlayerAddress());
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) { /* ignore */ }
        finally {
            log.debug("Connection closed for client {}", this.getPlayerAddress());
        }
    }
}
