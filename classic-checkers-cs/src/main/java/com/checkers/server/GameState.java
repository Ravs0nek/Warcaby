package com.checkers.server;

import com.checkers.common.PieceColor;

public interface GameState {
    void handleMove(GameSession session, PieceColor playerColor, String moveNotation);
    String getStateName();
}