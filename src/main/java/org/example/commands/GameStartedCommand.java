package org.example.commands;


import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.PawnColor;

@AllArgsConstructor
@Data
public class GameStartedCommand extends Command {
    private String gameId;
    private int boardSize;
    private PawnColor playerColor;
    private PawnColor firstTurn;
    private boolean hasTwoPlayers;
}
