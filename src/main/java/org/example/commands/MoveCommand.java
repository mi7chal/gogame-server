package org.example.commands;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MoveCommand extends Command {
    private int x;
    private int y;
    private String code;
}
