package com.checkers.common;

public class BoardFactory {


    public static Board createStandardBoard() {
        Board board = new Board();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Field field = board.getField(row, col);
                if (!field.isDark()) {
                    continue;
                }
                if (row < 3) {
                    field.setPiece(new Piece(PieceColor.BLACK));
                } else if (row > 4) {
                    field.setPiece(new Piece(PieceColor.WHITE));
                }
            }
        }
        return board;
    }


    public static Board createEmptyBoard() {
        return new Board();
    }
}
