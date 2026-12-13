package com.checkers.server;

import com.checkers.common.PieceColor;

public class WaitingForPlayersState implements GameState {

    @Override
    public void handleMove(GameSession session, PieceColor playerColor, String moveNotation) {
        session.sendToPlayer(playerColor, "INVALID_MOVE Oczekiwanie na drugiego gracza.");
    }

    @Override
    public String getStateName() {
        return "WAITING_FOR_PLAYERS";
    }
}