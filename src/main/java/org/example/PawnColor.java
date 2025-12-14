package org.example;

public enum PawnColor {
    BLACK,
    WHITE;

    public String symbol() {
        return this == BLACK ? "B" : "W";
    }
}
