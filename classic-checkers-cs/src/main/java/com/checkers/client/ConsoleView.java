package com.checkers.client;

import com.checkers.common.Board;
import com.checkers.common.Field;
import com.checkers.common.Piece;
import com.checkers.common.PieceColor;

public class ConsoleView {

    public void renderBoard(Board board) {
        System.out.println("\n    A B C D E F G H");
        System.out.println("  +-----------------+");

        for (int row = 0; row < Board.SIZE; row++) {
            int rowLabel = 8 - row;
            System.out.print(rowLabel + " | ");

            for (int col = 0; col < Board.SIZE; col++) {
                Field field = board.getField(row, col);
                if (!field.isDark()) {
                    System.out.print("  ");
                } else if (field.isEmpty()) {
                    System.out.print(". ");
                } else {
                    Piece piece = field.getPiece();
                    char symbol = (piece.getColor() == PieceColor.WHITE)
                            ? (piece.isKing() ? 'W' : 'w')
                            : (piece.isKing() ? 'B' : 'b');
                    System.out.print(symbol + " ");
                }
            }

            System.out.println("| " + rowLabel);
        }

        System.out.println("  +-----------------+");
        System.out.println("    A B C D E F G H");
        System.out.println("Legenda: [w] Białe | [b] Czarne | [.] Puste ciemne pole\n");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }
}