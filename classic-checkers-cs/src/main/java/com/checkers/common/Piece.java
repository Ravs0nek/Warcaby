package com.checkers.common;

public class Piece {
    private final PieceColor color;
    private boolean isKing;

    public Piece(PieceColor color) {
        this.color = color;
        this.isKing = false;
    }

    public PieceColor getColor() {
        return color;
    }

    public boolean isKing() {
        return isKing;
    }

    public void promoteToKing() {
        this.isKing = true;
    }
}
