package com.checkers.server;

import com.checkers.common.PieceColor;
import com.checkers.common.Position;

public class TurnState implements GameState {
    private final PieceColor activeColor;

    public TurnState(PieceColor activeColor) {
        this.activeColor = activeColor;
    }

    @Override
    public void handleMove(GameSession session, PieceColor playerColor, String moveNotation) {
        if (playerColor != activeColor) {
            session.sendToPlayer(playerColor, "INVALID_MOVE Teraz jest tura gracza: " + activeColor);
            return;
        }

        String[] parts = moveNotation.split("-");
        if (parts.length != 2) {
            session.sendToPlayer(playerColor, "INVALID_MOVE Niepoprawny format. Użyj np. A3-B4");
            return;
        }

        try {
            Position from = Position.fromNotation(parts[0].trim());
            Position to = Position.fromNotation(parts[1].trim());

            if (!session.getRuleSet().isValidMove(session.getBoard(), from, to, playerColor)) {
                session.sendToPlayer(playerColor, "INVALID_MOVE Ruch niedozwolony przez zasady gry.");
                return;
            }

            session.getRuleSet().executeMove(session.getBoard(), from, to);
            session.broadcast("VALID_MOVE " + from.toNotation() + "-" + to.toNotation());

            PieceColor nextColor = activeColor.opposite();

            // Sprawdzenie warunku końca gry (brak pionów lub brak legalnych ruchów przeciwnika)
            if (session.getBoard().countPieces(nextColor) == 0
                    || !session.getRuleSet().hasAnyValidMoves(session.getBoard(), nextColor)) {
                session.setState(new GameOverState(activeColor));
                session.broadcast("GAME_OVER " + activeColor);
            } else {
                session.setState(new TurnState(nextColor));
                session.broadcast("TURN " + nextColor);
            }

        } catch (IllegalArgumentException e) {
            session.sendToPlayer(playerColor, "INVALID_MOVE " + e.getMessage());
        }
    }

    @Override
    public String getStateName() {
        return "TURN_" + activeColor;
    }
}