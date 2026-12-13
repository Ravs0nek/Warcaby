package com.checkers.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Iteration1RuleSetTest {

    private RuleSet ruleSet;

    @BeforeEach
    void setUp() {
        ruleSet = new Iteration1RuleSet();
    }

    @Test
    void shouldAllowValidForwardDiagonalMoveForWhiteAndBlack() {
        Board board = BoardFactory.createStandardBoard();

        // Biały pion A3 -> B4 (do przodu w górę)
        Position a3 = Position.fromNotation("A3");
        Position b4 = Position.fromNotation("B4");
        assertTrue(ruleSet.isValidMove(board, a3, b4, PieceColor.WHITE));
        ruleSet.executeMove(board, a3, b4);
        assertNull(board.getPieceAt(a3));
        assertEquals(PieceColor.WHITE, board.getPieceAt(b4).getColor());

        // Czarny pion B6 -> A5 (do przodu w dół)
        Position b6 = Position.fromNotation("B6");
        Position a5 = Position.fromNotation("A5");
        assertTrue(ruleSet.isValidMove(board, b6, a5, PieceColor.BLACK));
    }

    @Test
    void shouldRejectBackwardMoveWithoutCapture() {
        Board board = BoardFactory.createEmptyBoard();
        Position d4 = Position.fromNotation("D4"); // ciemne pole (row=4, col=3)
        Position c3 = Position.fromNotation("C3"); // ciemne pole (row=5, col=2)
        board.placePiece(d4, new Piece(PieceColor.WHITE));

        assertFalse(ruleSet.isValidMove(board, d4, c3, PieceColor.WHITE));
    }

    @Test
    void shouldRejectMovingOpponentsPieceOrMovingOntoOccupiedField() {
        Board board = BoardFactory.createStandardBoard();

        // Próba ruszenia czarnym pionem przez białego gracza
        assertFalse(ruleSet.isValidMove(board,
                Position.fromNotation("B6"), Position.fromNotation("A5"), PieceColor.WHITE));

        // Próba ruchu na zajęte własne pole (A1 -> B2)
        assertFalse(ruleSet.isValidMove(board,
                Position.fromNotation("A1"), Position.fromNotation("B2"), PieceColor.WHITE));
    }

    @Test
    void shouldAllowSingleForwardCaptureAndRemoveCapturedPiece() {
        Board board = BoardFactory.createEmptyBoard();
        Position c3 = Position.fromNotation("C3");
        Position d4 = Position.fromNotation("D4");
        Position e5 = Position.fromNotation("E5");

        board.placePiece(c3, new Piece(PieceColor.WHITE));
        board.placePiece(d4, new Piece(PieceColor.BLACK));

        assertTrue(ruleSet.isValidMove(board, c3, e5, PieceColor.WHITE));
        ruleSet.executeMove(board, c3, e5);

        assertNull(board.getPieceAt(c3));
        assertNull(board.getPieceAt(d4)); // Zbity czarny pion musi zniknąć
        assertEquals(PieceColor.WHITE, board.getPieceAt(e5).getColor());
    }

    @Test
    void shouldAllowSingleBackwardCapture() {
        Board board = BoardFactory.createEmptyBoard();
        Position e5 = Position.fromNotation("E5");
        Position d4 = Position.fromNotation("D4");
        Position c3 = Position.fromNotation("C3");

        board.placePiece(e5, new Piece(PieceColor.WHITE));
        board.placePiece(d4, new Piece(PieceColor.BLACK));

        // Bicie do tyłu przez białego piona (E5 -> C3)
        assertTrue(ruleSet.isValidMove(board, e5, c3, PieceColor.WHITE));
        ruleSet.executeMove(board, e5, c3);

        assertNull(board.getPieceAt(d4));
        assertEquals(PieceColor.WHITE, board.getPieceAt(c3).getColor());
    }

    @Test
    void shouldRejectCaptureOverOwnPieceOrWhenLandingFieldIsOccupied() {
        Board board = BoardFactory.createEmptyBoard();
        Position c3 = Position.fromNotation("C3");
        Position d4 = Position.fromNotation("D4");
        Position e5 = Position.fromNotation("E5");

        // Próba przeskoczenia własnego piona
        board.placePiece(c3, new Piece(PieceColor.WHITE));
        board.placePiece(d4, new Piece(PieceColor.WHITE));
        assertFalse(ruleSet.isValidMove(board, c3, e5, PieceColor.WHITE));

        // Próba bicia piona przeciwnika, gdy pole za nim (E5) jest zajęte
        board.removePiece(d4);
        board.placePiece(d4, new Piece(PieceColor.BLACK));
        board.placePiece(e5, new Piece(PieceColor.BLACK));
        assertFalse(ruleSet.isValidMove(board, c3, e5, PieceColor.WHITE));
    }

    @Test
    void shouldDetectWhenPlayerHasNoValidMovesLeft() {
        Board board = BoardFactory.createEmptyBoard();
        // Ustawiamy pojedynczy czarny pion w rogu A1 (wiersz 7, kolumna 0) - brak ruchu w dół (poza planszą)
        board.placePiece(Position.fromNotation("A1"), new Piece(PieceColor.BLACK));

        assertFalse(ruleSet.hasAnyValidMoves(board, PieceColor.BLACK));
        assertFalse(ruleSet.hasAnyValidMoves(board, PieceColor.WHITE)); // Brak białych pionów
    }

    @Test
    void shouldParseMoveCommandCorrectly() {
        MoveCommand cmd = MoveCommand.fromNotation(PieceColor.WHITE, "a3-b4");
        assertEquals(PieceColor.WHITE, cmd.getPlayerColor());
        assertEquals(Position.fromNotation("A3"), cmd.getFrom());
        assertEquals(Position.fromNotation("B4"), cmd.getTo());
        assertEquals("A3-B4", cmd.toNotation());
    }
}