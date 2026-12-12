package com.checkers.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class BoardTest {

    @Test
    void shouldConvertNotationCorrectly() {
        Position a1 = Position.fromNotation("A1");
        assertEquals(7, a1.getRow());
        assertEquals(0, a1.getCol());
        assertEquals("A1", a1.toNotation());

        Position h8 = Position.fromNotation("H8");
        assertEquals(0, h8.getRow());
        assertEquals(7, h8.getCol());
        assertEquals("H8", h8.toNotation());
    }

    @Test
    void shouldThrowExceptionForInvalidNotation() {
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("I3"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("A9"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("A10"));
    }

    @Test
    void shouldInitializeStandardBoardWith12PiecesEach() {
        Board board = BoardFactory.createStandardBoard();

        assertEquals(12, board.countPieces(PieceColor.WHITE));
        assertEquals(12, board.countPieces(PieceColor.BLACK));

        assertTrue(board.getField(Position.fromNotation("A1")).isDark());
        assertEquals(PieceColor.WHITE, board.getPieceAt(Position.fromNotation("A1")).getColor());

        assertFalse(board.getField(Position.fromNotation("B1")).isDark());
        assertTrue(board.getField(Position.fromNotation("B1")).isEmpty());

        assertTrue(board.getField(Position.fromNotation("B4")).isEmpty());
        assertTrue(board.getField(Position.fromNotation("C5")).isEmpty());
    }

    @Test
    void shouldNotAllowPlacingPieceOnLightField() {
        Board board = BoardFactory.createEmptyBoard();
        Position lightField = Position.fromNotation("A2"); 

        assertThrows(IllegalStateException.class, () ->
            board.placePiece(lightField, new Piece(PieceColor.WHITE))
        );
    }

    @Test
    void shouldMovePieceBetweenDarkFields() {
        Board board = BoardFactory.createStandardBoard();
        Position from = Position.fromNotation("A3");
        Position to = Position.fromNotation("B4");

        board.movePiece(from, to);

        assertTrue(board.getField(from).isEmpty());
        assertNotNull(board.getPieceAt(to));
        assertEquals(PieceColor.WHITE, board.getPieceAt(to).getColor());
    }
}
