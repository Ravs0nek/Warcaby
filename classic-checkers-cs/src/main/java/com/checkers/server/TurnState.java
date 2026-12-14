package com.checkers.server;

import com.checkers.common.MoveCommand;
import com.checkers.common.PieceColor;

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

        try {
            MoveCommand command = MoveCommand.fromNotation(playerColor, moveNotation);

            if (!session.getRuleSet().isValidMove(
                    session.getBoard(), command.getFrom(), command.getTo(), command.getPlayerColor())) {
                session.sendToPlayer(playerColor, "INVALID_MOVE Ruch niedozwolony przez zasady gry.");
                return;
            }

            session.getRuleSet().executeMove(session.getBoard(), command.getFrom(), command.getTo());
            session.broadcast("VALID_MOVE " + command.toNotation());

            PieceColor nextColor = activeColor.opposite();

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