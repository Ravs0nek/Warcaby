package com.checkers.common;

public class Field {
    private final Position position;
    private final boolean isDark;
    private Piece piece;

    public Field(Position position, boolean isDark) {
        this.position = position;
        this.isDark = isDark;
        this.piece = null;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isDark() {
        return isDark;
    }

    public boolean isEmpty() {
        return piece == null;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        if (!isDark && piece != null) {
            throw new IllegalStateException("Piony mogą stać wyłącznie na ciemnych polach!");
        }
        this.piece = piece;
    }
}
