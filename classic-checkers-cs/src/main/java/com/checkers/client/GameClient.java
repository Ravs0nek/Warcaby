package com.checkers.client;

import com.checkers.common.Board;
import com.checkers.common.BoardFactory;
import com.checkers.common.Iteration1RuleSet;
import com.checkers.common.MoveCommand;
import com.checkers.common.PieceColor;
import com.checkers.common.RuleSet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class GameClient {
    private static final String HOST = "localhost";
    private static final int PORT = 8888;

    private final Board localBoard;
    private final RuleSet ruleSet;
    private final ConsoleView view;
    private PieceColor myColor;

    public GameClient() {
        this.localBoard = BoardFactory.createStandardBoard();
        this.ruleSet = new Iteration1RuleSet();
        this.view = new ConsoleView();
    }

    public void start() {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            view.showMessage("Połączono z serwerem warcabów (" + HOST + ":" + PORT + ")");

            Thread listenerThread = new Thread(() -> handleServerMessages(in));
            listenerThread.setDaemon(true);
            listenerThread.start();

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
            view.showMessage("Błąd połączenia z serwerem: " + e.getMessage());
        }
    }

    private void handleServerMessages(BufferedReader in) {
        try {
            String msg;
            while ((msg = in.readLine()) != null) {
                if (msg.startsWith("ASSIGN ")) {
                    this.myColor = PieceColor.valueOf(msg.substring(7).trim());
                    view.showMessage(">>> Przydzielono Ci kolor: " + myColor);
                    if (myColor == PieceColor.WHITE) {
                        view.showMessage("Oczekiwanie na dołączenie drugiego gracza...");
                    }

                } else if (msg.equals("START")) {
                    view.showMessage("\n=== GRA ROZPOCZĘTA! ===");
                    view.renderBoard(localBoard);

                } else if (msg.startsWith("VALID_MOVE ")) {
                    String notation = msg.substring(11).trim();
                    MoveCommand cmd = MoveCommand.fromNotation(PieceColor.WHITE, notation);
                    ruleSet.executeMove(localBoard, cmd.getFrom(), cmd.getTo());
                    view.showMessage("\nWykonano ruch: " + notation);
                    view.renderBoard(localBoard);

                } else if (msg.startsWith("INVALID_MOVE ")) {
                    view.showMessage("[BŁĄD] " + msg.substring(13));

                } else if (msg.startsWith("TURN ")) {
                    PieceColor turnColor = PieceColor.valueOf(msg.substring(5).trim());
                    if (turnColor == myColor) {
                        view.showMessage(">>> TWOJA TURA (" + myColor + "). Wpisz ruch (np. A3-B4):");
                    } else {
                        view.showMessage("Tura przeciwnika (" + turnColor + ")...");
                    }

                } else if (msg.startsWith("GAME_OVER ")) {
                    view.showMessage("\n===============================");
                    view.showMessage("KONIEC GRY! Wygrywa: " + msg.substring(10));
                    view.showMessage("===============================");

                } else {
                    view.showMessage("[SERWER] " + msg);
                }
            }
        } catch (IOException e) {
            view.showMessage("Połączenie z serwerem zostało zamknięte.");
        }
    }

    public static void main(String[] args) {
        new GameClient().start();
    }
}