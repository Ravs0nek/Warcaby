package com.checkers.server;

import com.checkers.common.Board;
import com.checkers.common.BoardFactory;
import com.checkers.common.PieceColor;
import com.checkers.common.RuleSet;

import java.util.EnumMap;
import java.util.Map;

public class GameSession {
    private final Board board;
    private final RuleSet ruleSet;
    private final Map<PieceColor, ClientHandler> players;
    private GameState currentState;

    public GameSession(RuleSet ruleSet) {
        this.board = BoardFactory.createStandardBoard();
        this.ruleSet = ruleSet;
        this.players = new EnumMap<>(PieceColor.class);
        this.currentState = new WaitingForPlayersState();
    }

    public synchronized PieceColor registerPlayer(ClientHandler handler) {
        if (!players.containsKey(PieceColor.WHITE)) {
            players.put(PieceColor.WHITE, handler);
            handler.sendMessage("ASSIGN WHITE");
            return PieceColor.WHITE;
        } else if (!players.containsKey(PieceColor.BLACK)) {
            players.put(PieceColor.BLACK, handler);
            handler.sendMessage("ASSIGN BLACK");
            startGame();
            return PieceColor.BLACK;
        }
        return null; // Sesja pełna
    }

    private void startGame() {
        this.currentState = new TurnState(PieceColor.WHITE);
        broadcast("START");
        broadcast("TURN WHITE");
    }

    public synchronized void processMove(PieceColor playerColor, String moveNotation) {
        currentState.handleMove(this, playerColor, moveNotation);
    }

    public synchronized void handleDisconnect(PieceColor disconnectedColor) {
        if (disconnectedColor != null && !(currentState instanceof GameOverState)) {
            PieceColor winner = disconnectedColor.opposite();
            setState(new GameOverState(winner));
            broadcast("GAME_OVER " + winner + " (Przeciwnik opuścił grę)");
        }
    }

    public void sendToPlayer(PieceColor color, String message) {
        ClientHandler handler = players.get(color);
        if (handler != null) {
            handler.sendMessage(message);
        }
    }

    public void broadcast(String message) {
        for (ClientHandler handler : players.values()) {
            handler.sendMessage(message);
        }
    }

    public void setState(GameState newState) {
        this.currentState = newState;
    }

    public Board getBoard() {
        return board;
    }

    public RuleSet getRuleSet() {
        return ruleSet;
    }
}