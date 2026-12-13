package com.checkers.server;

import com.checkers.common.PieceColor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final GameSession session;
    private PrintWriter out;
    private BufferedReader in;
    private PieceColor playerColor;

    public ClientHandler(Socket socket, GameSession session) {
        this.socket = socket;
        this.session = session;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            this.playerColor = session.registerPlayer(this);
            if (playerColor == null) {
                sendMessage("ERROR Sesja gry jest już pełna.");
                socket.close();
                return;
            }

            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("MOVE ")) {
                    String moveNotation = line.substring(5).trim();
                    session.processMove(playerColor, moveNotation);
                } else if (line.equalsIgnoreCase("QUIT")) {
                    break;
                } else {
                    sendMessage("ERROR Nieznana komenda: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Połączenie z graczem " + playerColor + " zostało przerwane.");
        } finally {
            session.handleDisconnect(playerColor);
            closeConnection();
        }
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    private void closeConnection() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }
}