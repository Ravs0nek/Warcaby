package com.checkers.server;

import com.checkers.common.Iteration1RuleSet;
import com.checkers.common.RuleSet;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {
    public static final int DEFAULT_PORT = 8888;

    public static void main(String[] args) {
        RuleSet ruleSet = new Iteration1RuleSet();
        GameSession session = new GameSession(ruleSet);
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