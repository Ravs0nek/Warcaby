package com.checkers.server;

import com.checkers.common.Board;
import com.checkers.common.PieceColor;
import com.checkers.common.Position;
import com.checkers.common.RuleSet;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {
    public static final int DEFAULT_PORT = 8888;

    public static void main(String[] args) {
        // Tymczasowy stub reguł na Dzień 1 (jutro zostanie zastąpiony przez Iteration1RuleSet)
        RuleSet temporaryRuleSet = new RuleSet() {
            @Override
            public boolean isValidMove(Board board, Position from, Position to, PieceColor playerColor) {
                return board.getPieceAt(from) != null
                        && board.getPieceAt(from).getColor() == playerColor
                        && board.getField(to).isDark()
                        && board.getField(to).isEmpty();
            }

            @Override
            public void executeMove(Board board, Position from, Position to) {
                board.movePiece(from, to);
            }

            @Override
            public boolean hasAnyValidMoves(Board board, PieceColor playerColor) {
                return true;
            }
        };

        GameSession session = new GameSession(temporaryRuleSet);
        System.out.println("Serwer warcabów uruchomiony na porcie " + DEFAULT_PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(DEFAULT_PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nowe połączenie: " + clientSocket.getInetAddress());
                ClientHandler handler = new ClientHandler(clientSocket, session);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Błąd serwera: " + e.getMessage());
        }
    }
}