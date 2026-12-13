package com.checkers.common;

public class Iteration1RuleSet implements RuleSet {

    @Override
    public boolean isValidMove(Board board, Position from, Position to, PieceColor playerColor) {
        if (board == null || from == null || to == null || playerColor == null) {
            return false;
        }

        Field sourceField = board.getField(from);
        Field targetField = board.getField(to);

        if (!sourceField.isDark() || !targetField.isDark() || !targetField.isEmpty()) {
            return false;
        }

        Piece movingPiece = sourceField.getPiece();
        if (movingPiece == null || movingPiece.getColor() != playerColor) {
            return false;
        }

        int rowDiff = to.getRow() - from.getRow();
        int colDiff = to.getCol() - from.getCol();
        int absRowDiff = Math.abs(rowDiff);
        int absColDiff = Math.abs(colDiff);

        if (absRowDiff != absColDiff) {
            return false;
        }

        if (absRowDiff == 1) {
            int forwardDirection = (playerColor == PieceColor.WHITE) ? -1 : 1;
            return rowDiff == forwardDirection;
        }

        if (absRowDiff == 2) {
            int midRow = (from.getRow() + to.getRow()) / 2;
            int midCol = (from.getCol() + to.getCol()) / 2;
            Piece jumpedPiece = board.getPieceAt(new Position(midRow, midCol));

            return jumpedPiece != null && jumpedPiece.getColor() == playerColor.opposite();
        }

        return false;
    }

    @Override
    public void executeMove(Board board, Position from, Position to) {
        Piece movingPiece = board.getPieceAt(from);
        if (movingPiece == null || !isValidMove(board, from, to, movingPiece.getColor())) {
            throw new IllegalArgumentException("Próba wykonania nielegalnego ruchu: " + from + "-" + to);
        }

        int rowDiff = Math.abs(to.getRow() - from.getRow());

        if (rowDiff == 2) {
            int midRow = (from.getRow() + to.getRow()) / 2;
            int midCol = (from.getCol() + to.getCol()) / 2;
            board.removePiece(new Position(midRow, midCol));
        }

        board.movePiece(from, to);
    }

    @Override
    public boolean hasAnyValidMoves(Board board, PieceColor playerColor) {
        int[] directions = {-2, -1, 1, 2};

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position from = new Position(row, col);
                Piece piece = board.getPieceAt(from);

                if (piece == null || piece.getColor() != playerColor) {
                    continue;
                }

                for (int dRow : directions) {
                    for (int dCol : directions) {
                        if (Math.abs(dRow) != Math.abs(dCol)) {
                            continue;
                        }
                        int targetRow = row + dRow;
                        int targetCol = col + dCol;
                        if (Position.isValidCoordinate(targetRow, targetCol)) {
                            Position to = new Position(targetRow, targetCol);
                            if (isValidMove(board, from, to, playerColor)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
}