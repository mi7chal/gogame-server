package org.example.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.PawnColor;

@AllArgsConstructor
@Data
public class UpdateBoardCommand extends Command {
    private PawnColor[][] board;
    private PawnColor currentTurn;
}
