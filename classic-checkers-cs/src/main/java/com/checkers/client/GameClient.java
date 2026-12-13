package com.checkers.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class GameClient {
    private static final String HOST = "localhost";
    private static final int PORT = 8888;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Połączono z serwerem warcabów (" + HOST + ":" + PORT + ")");

            // Wątek nasłuchujący odpowiedzi z serwera
            Thread listenerThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println("[SERWER] " + serverMessage);
                    }
                } catch (IOException e) {
                    System.out.println("Rozłączono z serwerem.");
                }
            });
            listenerThread.setDaemon(true);
            listenerThread.start();

            // Główna pętla czytająca ruchy gracza z konsoli
            System.out.println("Wpisz ruch w formacie np. A3-B4 (lub 'QUIT' aby wyjść):");
            while (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("QUIT")) {
                    out.println("QUIT");
                    break;
                }
                if (!input.isEmpty()) {
                    out.println("MOVE " + input.toUpperCase());
                }
            }

        } catch (IOException e) {
            System.err.println("Nie udało się połączyć z serwerem: " + e.getMessage());
        }
    }
}