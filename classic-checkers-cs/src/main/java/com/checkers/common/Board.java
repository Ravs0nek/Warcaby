package com.checkers.common;

public class Board {
    public static final int SIZE = 8;
    private final Field[][] fields;

    public Board() {
        this.fields = new Field[SIZE][SIZE];
        initializeEmptyFields();
    }

    private void initializeEmptyFields() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                boolean isDark = (row + col) % 2 == 1;
                fields[row][col] = new Field(new Position(row, col), isDark);
            }
        }
    }

    public Field getField(Position position) {
        return fields[position.getRow()][position.getCol()];
    }

    public Field getField(int row, int col) {
        return getField(new Position(row, col));
    }

    public Piece getPieceAt(Position position) {
        return getField(position).getPiece();
    }

    public void placePiece(Position position, Piece piece) {
        getField(position).setPiece(piece);
    }

    public void removePiece(Position position) {
        getField(position).setPiece(null);
    }

    public void movePiece(Position from, Position to) {
        Piece piece = getPieceAt(from);
        if (piece == null) {
            throw new IllegalStateException("Brak piona na polu źródłowym: " + from);
        }
        if (!getField(to).isEmpty()) {
            throw new IllegalStateException("Pole docelowe jest zajęte: " + to);
        }
        removePiece(from);
        placePiece(to, piece);
    }

    public int countPieces(PieceColor color) {
        int count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece p = fields[row][col].getPiece();
                if (p != null && p.getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }
}
