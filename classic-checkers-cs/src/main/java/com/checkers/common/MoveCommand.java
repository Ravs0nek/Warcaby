package com.checkers.common;

import java.util.Objects;

public class MoveCommand {
    private final PieceColor playerColor;
    private final Position from;
    private final Position to;

    public MoveCommand(PieceColor playerColor, Position from, Position to) {
        this.playerColor = Objects.requireNonNull(playerColor, "Kolor gracza nie może być null");
        this.from = Objects.requireNonNull(from, "Pozycja startowa nie może być null");
        this.to = Objects.requireNonNull(to, "Pozycja docelowa nie może być null");
    }


    public static MoveCommand fromNotation(PieceColor playerColor, String notation) {
        if (notation == null || !notation.contains("-")) {
            throw new IllegalArgumentException("Niepoprawny format ruchu. Oczekiwano np. A3-B4");
        }
        String[] parts = notation.split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Niepoprawny format ruchu. Oczekiwano np. A3-B4");
        }
        Position from = Position.fromNotation(parts[0].trim());
        Position to = Position.fromNotation(parts[1].trim());
        return new MoveCommand(playerColor, from, to);
    }

    public PieceColor getPlayerColor() {
        return playerColor;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public String toNotation() {
        return from.toNotation() + "-" + to.toNotation();
    }

    @Override
    public String toString() {
        return playerColor + ": " + toNotation();
    }
}