package hu.nye.rushhour.model;

import java.util.Objects;

/**
 * An immutable cell coordinate on the board.
 *
 * Internally rows and columns are 0-based. For the user, columns are shown as
 * letters ({@code a, b, c, ...}) and rows as numbers starting at 1, so the internal
 * position (row 2, col 0) is displayed as {@code a3}. The game logic never depends
 * on this display format.
 */
public final class Position {

    /** 0-based row index. */
    private final int row;
    /** 0-based column index. */
    private final int col;

    /**
     * Creates a position.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Returns the 0-based row index.
     *
     * @return the row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the 0-based column index.
     *
     * @return the column index
     */
    public int getCol() {
        return col;
    }

    /**
     * Returns the neighbouring position a number of steps away in a direction.
     *
     * @param direction the direction to move in
     * @param steps     how many cells to move
     * @return the new position (may be outside the board)
     */
    public Position step(Direction direction, int steps) {
        return new Position(row + direction.getRowDelta() * steps, col + direction.getColDelta() * steps);
    }

    /**
     * Parses a user coordinate such as {@code a3} or {@code k12}
     * (column letter followed by a 1-based row number).
     *
     * @param text the coordinate text
     * @return the 0-based position
     * @throws IllegalArgumentException if the text is not a valid coordinate
     */
    public static Position parse(String text) {
        if (text == null || !text.trim().matches("(?i)[a-z][0-9]+")) {
            throw new IllegalArgumentException(
                    "Invalid cell '" + text + "' (expected a column letter and a row number, e.g. a3)");
        }
        String t = text.trim().toLowerCase();
        int col = t.charAt(0) - 'a';
        int row = Integer.parseInt(t.substring(1)) - 1;
        if (row < 0) {
            throw new IllegalArgumentException("Row numbers start at 1: '" + text + "'");
        }
        return new Position(row, col);
    }

    /**
     * Returns the user-facing coordinate, e.g. {@code a3}.
     *
     * @return the coordinate as letter + 1-based row number
     */
    public String toCoordinate() {
        return String.valueOf((char) ('a' + col)) + (row + 1);
    }

    /**
     * Compares two positions by row and column.
     *
     * @param o the other object
     * @return true if both positions denote the same cell
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Position)) {
            return false;
        }
        Position other = (Position) o;
        return row == other.row && col == other.col;
    }

    /**
     * Computes a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    /**
     * Returns the user-facing coordinate.
     *
     * @return same as {@link #toCoordinate()}
     */
    @Override
    public String toString() {
        return toCoordinate();
    }
}
