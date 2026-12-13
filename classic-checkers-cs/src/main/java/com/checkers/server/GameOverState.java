package com.checkers.server;

import com.checkers.common.PieceColor;

public class GameOverState implements GameState {
    private final PieceColor winner;

    public GameOverState(PieceColor winner) {
        this.winner = winner;
    }

    @Override
    public void handleMove(GameSession session, PieceColor playerColor, String moveNotation) {
        session.sendToPlayer(playerColor, "INVALID_MOVE Gra już się zakończyła. Zwycięzca: " + winner);
    }

    @Override
    public String getStateName() {
        return "GAME_OVER";
    }
}