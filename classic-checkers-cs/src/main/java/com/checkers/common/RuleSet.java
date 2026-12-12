package com.checkers.common;

public interface RuleSet {
    boolean isValidMove(Board board, Position from, Position to, PieceColor playerColor);
    void executeMove(Board board, Position from, Position to);
    boolean hasAnyValidMoves(Board board, PieceColor playerColor);
}
