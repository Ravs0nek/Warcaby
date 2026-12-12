package com.checkers.common;

import java.util.Objects;

public class Position {
    private final int row; 
    private final int col; 

    public Position(int row, int col) {
        if (!isValidCoordinate(row, col)) {
            throw new IllegalArgumentException("Pozycja poza planszą: (" + row + ", " + col + ")");
        }
        this.row = row;
        this.col = col;
    }

    public static boolean isValidCoordinate(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }


    public static Position fromNotation(String notation) {
        if (notation == null || notation.length() != 2) {
            throw new IllegalArgumentException("Niepoprawny format pola: " + notation);
        }
        char colChar = Character.toUpperCase(notation.charAt(0));
        char rowChar = notation.charAt(1);

        int col = colChar - 'A';
        int row = 8 - Character.getNumericValue(rowChar);

        if (!isValidCoordinate(row, col)) {
            throw new IllegalArgumentException("Pole poza zakresem A1-H8: " + notation);
        }
        return new Position(row, col);
    }

    public String toNotation() {
        char colChar = (char) ('A' + col);
        int rowNum = 8 - row;
        return "" + colChar + rowNum;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position position)) return false;
        return row == position.row && col == position.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return toNotation();
    }
}
