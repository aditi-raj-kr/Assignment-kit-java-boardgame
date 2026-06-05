package edu.kit.model;

/**
 * Represents a coordinate on the board.
 *
 * @param col the column index (0-6)
 * @param row the row index (0-6)
 * @author uiumq
 */
public record Position(int col, int row) {

    /**
     * Minimum string length for a valid position string.
     */
    private static final int MIN_LEN = 2;
    /**
     * Index of column character in input string.
     */
    private static final int COL_CHAR_IDX = 0;
    /**
     * Index of row character in input string.
     */
    private static final int ROW_CHAR_IDX = 1;
    /**
     * Base character for column index ('A' = column 0).
     */
    private static final char COL_BASE = 'A';
    /**
     * Base character for row index ('1' = row 0).
     */
    private static final char ROW_BASE = '1';
    /**
     * Minimum valid coordinate index.
     */
    private static final int MIN_COORD = 0;
    /**
     * Maximum valid coordinate index.
     */
    private static final int MAX_COORD = 6;
    /**
     * Offset to convert zero-based row index to 1-based row number.
     */
    private static final int ROW_OFFSET = 1;

    /**
     * Parses a string (e.g., "A1") into a Position.
     *
     * @param s the string representation
     * @return the position, or null if invalid
     */
    public static Position fromString(String s) {
        if (s == null || s.length() < MIN_LEN) {
            return null;
        }
        char c = s.toUpperCase().charAt(COL_CHAR_IDX);
        char r = s.charAt(ROW_CHAR_IDX);

        int colIndex = c - COL_BASE;
        int rowIndex = r - ROW_BASE; // '1' is char 49. '1'-'1' = 0.

        if (colIndex < MIN_COORD || colIndex > MAX_COORD || rowIndex < MIN_COORD || rowIndex > MAX_COORD) {
            return null;
        }
        return new Position(colIndex, rowIndex);
    }

    @Override
    public String toString() {
        char c = (char) (COL_BASE + col);
        int r = row + ROW_OFFSET;
        return "" + c + r;
    }

    /**
     * Calculates the Manhattan distance to another position.
     *
     * @param other the other position
     * @return the Manhattan distance
     */
    public int distance(Position other) {
        return Math.abs(this.col - other.col) + Math.abs(this.row - other.row);
    }
}